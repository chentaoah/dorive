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

### 1.1 实体、DTO 与 VO 的分层

Web 层只负责协议适配，领域对象不直接充当接口契约。Dorive 本身不提供 DTO/VO 基础设施，这套分层是使用建议，需要业务项目自行落地。

- 实体（如 `Order`）：领域模型，只在控制器内部、应用服务和仓储之间流转，不直接出现在请求体或响应体中。
- DTO（`AddDto`、`EditDto`、`ListDto`）：面向输入，只声明可写字段，负责绑定和格式校验。
- VO（`ListVo`、`DetailVo`）：面向输出，按白名单声明展示字段，负责枚举名称、金额和时间格式化。
- 查询对象（`OrderQuery`）：领域层的查询条件，由 DTO 的 `toQuery()` 翻译得到。

不直接暴露实体、不直接绑定实体的理由：

- 实体带有审计字段、内部字段和业务方法，直接序列化会泄漏内部结构；直接绑定请求体又会被客户端批量赋值，越权修改 `id`、`status`、`deleted` 等字段。
- 请求和响应职责不同：DTO 管必填、格式和默认值，VO 管展示字段与格式，合并成一个对象会让两边互相牵制。
- 接口字段变化只改 DTO/VO 和转换方法，不牵动实体、仓储和数据库；领域模型重构时也不会直接破坏已有接口。
- 成本、内部备注、逻辑删除、版本号等敏感字段只留在实体或持久化对象中，VO 不输出。

控制器仍然是普通 Spring MVC 控制器；DTO/VO 只是方法签名上的类型，不改变框架的参数绑定、返回值序列化流程。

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

### 2.3 接口对象与转换链路

接口对象按实体和职责分包：

```text
api/dto/order         AddDto、EditDto、ListDto
api/dto2/<随机包>      OrderDto（聚合传输对象）
api/vo/order          ListVo、DetailVo
api/vo2/<随机包>       OrderVo（聚合视图对象）
api/controller        OrderController
```

一次请求的转换链路：

```text
HTTP 请求
  -> AddDto / ListDto        （接口层，绑定和校验）
  -> Order / OrderQuery      （控制器内转换）
  -> OrderService            （应用层）
  -> OrderRepository         （领域层）
  -> Order                   （实体）
  -> ListVo / DetailVo       （控制器内转换）
  -> HTTP 响应（通常由 ResObject.data 承载）
```

- 转换集中在控制器，实体内部不做协议适配。
- 新增、修改、查询各自声明请求对象，不共用一个万能 DTO。
- 列表、详情按场景声明视图对象，不返回超大结构。
- 聚合级传输、视图对象分别用 DTO2、VO2 承载。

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

### 3.4 接口对象包与命名约定

| 对象 | 放在哪 | 命名约定 | 职责 |
| --- | --- | --- | --- |
| 新增请求 | `api/dto/<实体>` | `AddDto` | 只含可写字段，提供 `toEntity()` |
| 修改请求 | `api/dto/<实体>` | `EditDto` | 只含可编辑字段和主键，提供 `toEntity()` |
| 查询请求 | `api/dto/<实体>` | `ListDto` | 只含过滤和分页字段，提供 `toQuery()` |
| 列表视图 | `api/vo/<实体>` | `ListVo` | 由实体构造，只含列表展示字段 |
| 详情视图 | `api/vo/<实体>` | `DetailVo` | 由实体构造，只含详情展示字段 |
| 聚合传输 | `api/dto2/<随机包>` | `<实体>Dto` | 承载聚合或跨表结构，嵌套实体转 `XxxDto` |
| 聚合视图 | `api/vo2/<随机包>` | `<实体>Vo` | 由实体构造，嵌套实体转 `XxxVo` |

约定：

- DTO 自己提供 `toEntity()` 或 `toQuery()`，转换方法不散落在控制器和工具类。
- VO 只能从实体或数据对象构造，不能反向把 VO 转成实体。
- 转换只在控制器内发生，应用服务和领域层不接触 DTO、VO。
- 请求对象只声明可写字段，系统字段由服务端生成。
- 视图对象按白名单输出，敏感字段不进入 VO。
- `api/dto2`、`api/vo2` 的随机包名用于隔离聚合结构，避免和常规 DTO/VO 混在同一个包；只在普通 DTO/VO 表达不了层级结构时使用，不替代常规 DTO/VO。
- 完整的领域对象命名总表见 [命名与统一语言](11-命名与统一语言.md)。

### 3.5 转换职责分工

```text
DTO -> 实体 / 查询对象     控制器内，DTO 的 toEntity() / toQuery()
实体 -> VO                 控制器内，VO 构造函数
实体 -> 持久化 POJO        仓储实现，由实体工厂完成
```

- 接口层转换与持久化层转换互不越界：DTO/VO 不接触持久化对象，仓储和实体工厂不接触 DTO/VO。
- 持久化侧的字段映射、值对象和转换器见 [实体工厂与对象转换](08-实体工厂与对象转换.md)。

## 4. 使用方法

### 4.1 `Options` 的选择

| 场景 | 建议 |
| --- | --- |
| 列表、分页 | 按接口需要选择 `ROOT` 或 `ALL` |
| 详情 | 通常使用 `ALL`，返回完整聚合 |
| 新增、修改 | 通常使用 `ALL`，让子实体参与级联 |
| 删除 | 需要级联删除时使用 `ALL` |
| 只需要根实体字段 | 使用 `ROOT`，减少查询和传输 |

### 4.2 返回实体还是 VO

2.1 的示例直接返回了实体，只用于展示最小控制器；生产接口不建议这样做。

- 入参用 DTO、出参用 VO，实体只在控制器内部流转。
- 列表接口不要返回完整聚合，避免 N+1 查询和大对象；配合 `Options.ROOT` 控制查询范围。
- 统一返回结构时，VO 放进 `ResObject.data`：`ResObject.success(vo)`、`ResObject.success(List<ListVo>)`。`ResObject` 只负责返回信封（`code` / `message` / `data`），VO 负责 `data` 的内容，两者不冲突。
- 不使用 `ResObject` 的项目可以直接返回 VO 或自定义结构，但 DTO/VO 的分层方式不变。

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
public class AddDto {

    @NotNull
    private Integer customerId;

    @NotEmpty
    private List<AddItemDto> items;
}
```

```java
@PostMapping
public ResObject<Object> add(@Valid @RequestBody AddDto dto) {
    // ...
}
```

需要在依赖中加入 `spring-boot-starter-validation`。校验只约束 DTO 上的可写字段，`orderNo`、`status` 这类系统字段不进入 DTO，也就不需要校验。

### 4.6 新增与修改对象

新增请求只声明可写字段，系统字段不进入 DTO；嵌套集合逐项转换：

```java
public class AddDto {
    private Integer customerId;
    private List<AddItemDto> items;
    private ShippingAddressDto address;
    private String remark;

    public Order toEntity() {
        Order order = new Order();
        order.setCustomerId(customerId);
        order.setRemark(remark);
        order.setItems(items.stream().map(AddItemDto::toEntity).toList());
        order.setShippingAddress(address.toValueObject());
        return order;
    }
}
```

修改请求只包含可编辑字段和主键，未传字段保持原值：

```java
public class EditDto {
    private Integer id;
    private String remark;
    private ShippingAddressDto address;

    public Order toEntity() {
        Order order = new Order();
        order.setId(id);
        if (remark != null) {
            order.setRemark(remark);
        }
        if (address != null) {
            order.setShippingAddress(address.toValueObject());
        }
        return order;
    }
}
```

- 未传字段不覆盖已有值，状态变更走独立接口，不在 `EditDto` 里顺手改状态。
- 新增子项不接受外部指定 ID，子实体主键由系统生成。

### 4.7 查询请求与视图对象

查询请求把过滤字段翻译成查询对象：

```java
public class ListDto {
    private Integer customerId;
    private String orderNo;
    private Integer status;
    private Integer page;
    private Integer limit;

    public OrderQuery toQuery() {
        OrderQuery query = new OrderQuery();
        query.setCustomerId(customerId);
        query.setOrderNo(orderNo);
        query.setStatus(status);
        query.setPage(page);
        query.setLimit(limit);
        return query;
    }
}
```

视图对象由实体构造，完成状态名称、金额和时间格式化：

```java
public class ListVo {
    private Integer id;
    private String orderNo;
    private String statusName;
    private String payable;
    private String createTime;

    public ListVo(Order order) {
        this.id = order.getId();
        this.orderNo = order.getOrderNo();
        this.statusName = order.getStatus().getLabel();
        this.payable = order.getAmount().getPayable().toPlainString();
        this.createTime = order.getCreateTime()
                .format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
    }
}
```

控制器只做四件事：接收、转换、调用服务、返回。列表和分页返回 VO，新增、修改、删除返回操作结果，二者都装在 `ResObject` 里：

```java
@RestController
@RequestMapping("/orders")
public class OrderController {

    @Resource
    private OrderService orderService;

    @PostMapping("/list")
    public ResObject<List<ListVo>> list(@RequestBody ListDto dto) {
        List<Order> orders = orderService.list(Options.ALL, dto.toQuery());
        return ResObject.success(orders.stream().map(ListVo::new).toList());
    }

    @PostMapping
    public ResObject<Object> add(@RequestBody AddDto dto) {
        return orderService.add(Options.ALL, dto.toEntity());
    }

    @PutMapping
    public ResObject<Object> edit(@RequestBody EditDto dto) {
        return orderService.edit(Options.ALL, dto.toEntity());
    }
}
```

- 控制器不写业务规则、事务控制和数据库访问。
- 需要额外字段或组装逻辑时，在控制器里补充 VO 字段，不把展示逻辑塞回 DTO。
- VO 只覆盖展示需要的字段，状态名称、金额和时间格式等按需手工补充。

### 4.8 聚合传输与聚合视图

普通 DTO/VO 表达不了嵌套聚合时，用 DTO2、VO2 承载整棵结构：

```java
public class OrderDto {
    private Integer id;
    private List<OrderItemDto> items;

    public OrderDto(Order order) {
        this.id = order.getId();
        this.items = order.getItems().stream().map(OrderItemDto::new).toList();
    }
}
```

```java
public class OrderVo {
    private Integer id;
    private List<OrderItemVo> items;

    public OrderVo(Order order) {
        this.id = order.getId();
        this.items = order.getItems().stream().map(OrderItemVo::new).toList();
    }
}
```

### 4.9 转换方向与字段差异

| 转换 | 发生环节 | 负责对象 | 规则 |
| --- | --- | --- | --- |
| 请求体 -> DTO | 接口入口 | 请求对象 | 只绑定外部字段，校验在请求对象上声明 |
| DTO -> 实体 | 控制器调用服务前 | DTO 的 `toEntity()` | 只映射可写字段；主键只在修改场景传入，编号、状态、审计字段由系统生成 |
| DTO -> 查询对象 | 控制器调用服务前 | DTO 的 `toQuery()` | 只映射过滤字段；分页、排序做白名单 |
| 实体 -> VO | 服务返回后 | VO 构造函数 | 白名单输出；枚举转名称、金额和时间转展示格式 |
| 实体 -> 跨模块数据对象 | 跨模块契约 | 实体转换方法 | 只输出调用方需要的字段 |
| 实体 <-> 持久化对象 | 仓储实现内 | 实体工厂 | 只在基础设施层发生，不越过仓储 |

| 对象 | 典型字段 | 不应出现 |
| --- | --- | --- |
| `AddDto` | `customerId`、`items[].productId`、`items[].quantity`、`address`、`remark` | `orderNo`、`status`、`payable`、`createTime`、`deleted` |
| `EditDto` | `id`、`remark`、`address` | `orderNo`、`status`、`payable`、`createTime` |
| `Order` | `id`、`orderNo`、`customerId`、`status`、`items`、`amount`、`shippingAddress`、`createTime` | `customerName`、`statusName`、格式化后的金额和时间 |
| `ListVo` | `id`、`orderNo`、`customerName`、`status`、`statusName`、`payable`、`createTime` | `cost`、`deleted`、`version`、`internalRemark` |
| `OrderQuery` | `customerId`、`orderNo`、`status`、`createTimeStartAt`、`createTimeEndAt`、`page`、`limit`、`sortBy`、`order` | 展示字段、实体对象、持久化字段 |

### 4.10 转换规则

1. **单向转换**：DTO 只进实体/查询对象，实体只出 VO，不反向把 VO 当请求对象。
2. **字段白名单**：只映射明确允许的字段，不把整个 DTO 或实体自动拷贝。
3. **系统字段服务端生成**：`orderNo`、`status`、`createTime`、`updateTime`、`deleted` 不接受客户端赋值；主键只在修改场景传入。
4. **校验分层**：格式、必填、长度在 DTO 校验；业务不变量在实体方法中保证。
5. **嵌套转换**：集合逐项转换，子项 ID 由系统生成；新增子项不接受外部指定 ID。
6. **更新语义**：`EditDto` 只包含可编辑字段；未传字段不覆盖已有值，状态变更走独立接口。
7. **枚举转换**：DTO 使用 `code`，实体使用枚举，VO 输出 `code` 和 `label`，不依赖 `ordinal()`，也不直接输出 `name()`。
8. **格式转换**：金额在实体使用 `BigDecimal`，在 VO 按接口约定格式化；时间同理。
9. **不写业务逻辑**：转换方法只做字段搬运、默认值、枚举和格式转换，不做状态判断和金额计算。
10. **不跨越仓储**：实体与持久化对象的转换只在仓储实现内发生，DTO/VO 不接触持久化对象。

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

### 5.4 接口对象分层约束

- 控制器直接返回实体，说明接口和领域模型耦合。
- DTO 里出现 `orderNo`、`status`、`deleted`，存在越权赋值风险。
- VO 里出现 `cost`、`internalRemark`、`version`，敏感字段泄漏。
- 实体上堆序列化注解来适配接口，说明缺少 VO。
- DTO 和 VO 合并成一个对象，请求和响应职责混在一起。
- 转换写在仓储或 Mapper 中，接口对象渗入基础设施层。
- 修改接口复用新增 DTO，未传字段被覆盖成 `null`。
- 枚举直接输出 `name()` 或依赖 `ordinal()`，接口和数据结构不稳定。
- 转换方法里写状态流转和金额计算，业务规则散落到接口层。
- 列表接口直接返回实体集合，字段增减会直接影响调用方。
- 普通 DTO 已经够用却强行上 DTO2，层级结构会变复杂。

## 6. 常见问题

| 现象 | 原因 | 处理 |
| --- | --- | --- |
| 日期参数解析失败 | 格式不在支持范围 | 使用 10/13 位时间戳或 `yyyy-MM-dd HH:mm:ss` |
| `@RequestBody` 日期没有按预期解析 | `@InitBinder` 不处理 JSON body | 配置 Jackson `spring.jackson.date-format` |
| `${module_path}` 无法解析 | 使用了普通 Spring Boot 启动 | 改用 `SpringModularApplication` 或 Agent |
| 返回结果包含敏感字段 | 直接返回实体 | 使用 DTO/VO 或字段脱敏 |
| 子实体没有返回 | 使用了 `Options.ROOT` | 详情接口改用 `Options.ALL` |
| 客户端改了不该改的字段 | 请求体直接绑定实体 | 入参改用 `AddDto` / `EditDto`，只声明可写字段 |
| 修改后未传字段被清空 | 修改接口复用新增 DTO | 单独声明 `EditDto`，未传字段不覆盖 |
| 返回字段里出现 `cost`、`version` | VO 字段没有做白名单 | 只声明展示需要的字段 |
| 枚举显示成 `PAID` 或数字 | VO 直接输出 `name()` / `ordinal()` | 输出 `code` + `label` |

下一步阅读 [命名与统一语言](11-命名与统一语言.md)。
