# Web 层

## 1. 概念说明

`dorive-webmvc` 提供两件事：

1. `ResObject` 统一返回结构（在 `dorive-web` 中）。
2. 请求参数中的 `Date` 自动绑定。

Dorive 不提供全局异常处理、认证授权、参数校验框架；这些需要业务项目自行实现。

在框架中的角色：

- 控制器仍是 Spring MVC 的普通 `@RestController`；除模块化启动时改写路径前缀外，Dorive 不改变请求映射、参数绑定和返回值序列化流程。
- `ResObject` 只是返回体约定，不强制使用；项目已有统一错误码体系时可以不用。
- 日期绑定通过全局 `@RestControllerAdvice` + `@InitBinder` 注册，对查询参数、表单参数生效。
- 模块化启动时，`${module_path}` 由框架注入，用于给控制器路径加模块前缀。

边界：

- 跨域：使用 Spring MVC 的 `CorsRegistry` 或网关配置。
- 认证：使用 Spring Security、Sa-Token、网关鉴权等。
- 限流：使用网关、Sentinel、Resilience4j 等。
- 日志链路：使用 MDC、SkyWalking、OpenTelemetry 等。

Dorive 只负责领域模型、仓储、查询和事件。

## 2. 经典长相

### 2.1 控制器

```java
@RestController
@RequestMapping("/orders")
public class OrderController {

    @Resource
    private OrderService orderService;

    @PostMapping("/list")
    public ResObject<List<Order>> list(@RequestBody OrderQuery query) {
        return ResObject.success(orderService.list(Options.ALL, query));
    }

    @PostMapping("/page")
    public ResObject<Page<Order>> page(@RequestBody OrderQuery query) {
        return ResObject.success(orderService.page(Options.ALL, query));
    }

    @GetMapping("/{id}")
    public ResObject<Order> detail(@PathVariable Long id) {
        Order order = orderService.getRepository()
                .selectOneByPrimaryKey(Options.ALL, id);
        return order != null ? ResObject.success(order) : ResObject.failWith("订单不存在");
    }

    @PostMapping
    public ResObject<Object> add(@RequestBody Order order) {
        return orderService.add(Options.ALL, order);
    }

    @PutMapping
    public ResObject<Object> edit(@RequestBody Order order) {
        return orderService.edit(Options.ALL, order);
    }

    @DeleteMapping("/{id}")
    public ResObject<Object> delete(@PathVariable Integer id) {
        return orderService.delete(Options.ALL, id);
    }
}
```

### 2.2 返回结构

```json
{
  "code": 0,
  "message": "success",
  "data": {
    "total": 100,
    "current": 1,
    "size": 10,
    "records": []
  }
}
```

## 3. 声明方式

### 3.1 声明对照表

| 内容 | 声明/依赖 | 位置 | 说明 |
| --- | --- | --- | --- |
| 控制器 | `@RestController` + `@RequestMapping` | Controller 类 | 由 Spring MVC 扫描 |
| 统一返回 | 方法返回 `ResObject<T>` | Controller 方法 | 可选，推荐统一 |
| JSON 请求体 | `@RequestBody` | 方法参数 | 按需 |
| 日期绑定 | 框架自动注册，无需声明 | 全局 | 只对查询参数、表单参数生效 |
| 模块路径前缀 | `@RequestMapping("/${module_path}/...")` | Controller 类 | 仅模块化启动可用 |
| 全局异常处理 | `@RestControllerAdvice` + `@ExceptionHandler` | 业务项目 | 框架不提供 |
| Bean Validation | `spring-boot-starter-validation` + `@Valid` | 业务项目 | 框架不提供 |

### 3.2 `ResObject` 结构

```java
public class ResObject<T> {
    private int code;
    private String message;
    private T data;
}
```

| 常量/方法 | 说明 |
| --- | --- |
| `SUCCESS_CODE = 0` | 成功 |
| `FAILURE_CODE = -1` | 失败 |
| `success()` | 成功，无数据 |
| `success(T data)` | 成功，带数据 |
| `success(String message, T data)` | 成功，自定义消息 |
| `successWith(String message)` | 成功，自定义消息，无数据 |
| `failure()` | 失败，无数据 |
| `failure(T data)` | 失败，带数据 |
| `failure(String message, T data)` | 失败，自定义消息 |
| `failWith(String message)` | 失败，自定义消息，无数据 |
| `of(boolean flag)` | `true` 返回成功，否则失败 |
| `isSuccess()` / `isFailure()` | 判断结果，JSON 序列化时忽略 |

### 3.3 模块化请求前缀

如果使用 Dorive 模块化启动，可以把模块路径放到 `@RequestMapping` 中：

```java
@RestController
@RequestMapping("/${module_path}/orders")
public class OrderController {
    // ...
}
```

- `module_path` 的值由模块声明中的 `X-Module-Request-Prefix` 决定。
- 未配置时默认是 `模块名/版本`，例如 `shop-order/v1`。
- 解析后的路径类似 `/shop-order/v1/orders`。
- 只有模块化启动（`SpringModularApplication` 或 Agent）才会注入该属性；普通 Spring Boot 启动使用会解析失败。

详见 [模块定义文件](../微应用/06-模块定义文件.md)。

## 4. 使用方法

### 4.1 `Options` 的选择

| 场景 | 建议 |
| --- | --- |
| 列表、分页 | 按接口需要选择 `ROOT` 或 `ALL` |
| 详情 | 通常使用 `ALL`，返回完整聚合 |
| 新增、修改 | 通常使用 `ALL`，让子实体参与级联 |
| 删除 | 需要级联删除时使用 `ALL` |
| 只需要根实体字段 | 使用 `ROOT`，减少查询和传输 |

### 4.2 返回实体还是 DTO

示例为了简洁直接返回实体。生产项目建议：

- 返回 DTO / VO，避免暴露数据库字段和敏感字段。
- 列表接口不要返回完整聚合，避免 N+1 查询和大对象。
- 使用 `Options.ROOT` 控制查询范围。
- 对实体字段做脱敏或权限过滤。

### 4.3 日期参数绑定

框架为控制器参数中的 `Date` 注册了全局编辑器，无需额外配置。支持的格式：

| 输入 | 解析 |
| --- | --- |
| 10 位数字 | 当作秒级时间戳 |
| 13 位数字 | 当作毫秒级时间戳 |
| `yyyy-MM-dd HH:mm:ss` | 按日期时间解析 |

空字符串会被忽略，保持 `null`。

### 4.4 统一异常处理

Dorive 没有内置全局异常处理器。建议在业务项目中添加：

```java
@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(IllegalArgumentException.class)
    public ResObject<Object> handleIllegalArgument(IllegalArgumentException e) {
        return ResObject.failWith(e.getMessage());
    }

    @ExceptionHandler(Exception.class)
    public ResObject<Object> handleException(Exception e) {
        // 记录日志
        return ResObject.failWith("系统繁忙，请稍后重试");
    }
}
```

建议：

- 业务异常返回明确的 `code` 和 `message`。
- 系统异常记录日志，不把堆栈返回给前端。
- 如果项目已有统一错误码体系，可以不使用 `ResObject`，直接返回自定义结构。

### 4.5 参数校验

Dorive 只提供唯一约束校验（`@UniqueConstraint` + `BaseService`），不提供通用的 Bean Validation 集成。

可以使用 Spring Boot 自带的校验：

```java
public class OrderAddDTO {

    @NotBlank
    private String orderNo;

    @NotNull
    private List<OrderItemDTO> items;
}
```

```java
@PostMapping
public ResObject<Object> add(@Valid @RequestBody OrderAddDTO dto) {
    // ...
}
```

需要在依赖中加入 `spring-boot-starter-validation`。

## 5. 条件约束

### 5.1 日期绑定范围

- 只对查询参数、表单参数生效（`@InitBinder` 的范围）。
- `@RequestBody` 中的 JSON 日期不走这个编辑器，需要使用 Jackson 的日期格式配置。
- 其他长度的数字时间戳行为不保证，建议只使用 10 位或 13 位。

### 5.2 模块路径约束

`${module_path}` 只在模块化启动（`SpringModularApplication` 或 Agent）时注入，普通 Spring Boot 启动使用会解析失败；未配置 `X-Module-Request-Prefix` 时，默认值为 `模块名/版本`。

### 5.3 返回值与校验约束

- `ResObject` 约定 `code` 为 `0` 表示成功、`-1` 表示失败；`message` 的默认值分别是 `success` 和 `failure`。
- 直接返回实体可能泄露数据库字段和敏感字段，生产接口应使用 DTO / VO。
- 未捕获的异常会走 Spring Boot 默认错误响应，不会自动转成 `ResObject`；需要全局异常处理器自行转换。
- 通用参数校验需要业务项目引入 `spring-boot-starter-validation`，框架不提供。

## 6. 常见问题

| 现象 | 原因 | 处理 |
| --- | --- | --- |
| 日期参数解析失败 | 格式不在支持范围 | 使用 10/13 位时间戳或 `yyyy-MM-dd HH:mm:ss` |
| `@RequestBody` 日期没有按预期解析 | `@InitBinder` 不处理 JSON body | 配置 Jackson `spring.jackson.date-format` |
| `${module_path}` 无法解析 | 使用了普通 Spring Boot 启动 | 改用 `SpringModularApplication` 或 Agent |
| 返回结果包含敏感字段 | 直接返回实体 | 使用 DTO/VO 或字段脱敏 |
| 子实体没有返回 | 使用了 `Options.ROOT` | 详情接口改用 `Options.ALL` |

下一步阅读 [MyBatis 集成](10-MyBatis集成.md)。
