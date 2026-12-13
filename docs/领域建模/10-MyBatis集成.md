# MyBatis 集成

## 1. 概念说明

Dorive 当前内置的存储实现基于 MyBatis-Plus。MyBatis-Plus 负责 SQL 生成与执行，Dorive 负责实体映射、聚合级联和查询编排，两者通过 Mapper 与 `TableInfo` 衔接。

在框架中的角色：

- 构建仓储时，框架读取 `@Repository(dataSource = ...)` 指向的 Mapper Bean，从 Mapper 的直接泛型接口解析 POJO 类型，再通过 MyBatis-Plus 的 `TableInfo` 得到表名、主键和列映射。
- 增删改查由执行器调用 Mapper 的 `BaseMapper` / `EasyBaseMapper` 方法完成；实体 ↔ POJO 的转换由实体工厂完成，见 [实体工厂与对象转换](07-实体工厂与对象转换.md)。
- 分页走 MyBatis-Plus 分页插件；`QueryMode.SQL_EXECUTE` 走 MyBatis-Plus 的 `SqlRunner`。
- 框架不接管数据源与 `SqlSessionFactory`，业务项目按 MyBatis-Plus 的方式配置。

边界：Mapper 只做数据访问；业务规则、聚合装配、查询条件建模分别由服务、仓储、查询对象负责。

### 1.1 依赖

业务应用通常只需要：

```xml
<dependency>
    <groupId>com.gitee.digital-engine</groupId>
    <artifactId>dorive-launcher</artifactId>
    <version>4.0.3</version>
</dependency>
```

`dorive-launcher` 已经包含 `dorive-mybatis-plus` 和 MyBatis-Plus 的 Spring Boot Starter。数据库驱动需要自行引入。

如果需要单独使用 MyBatis-Plus 集成，可以只依赖：

```xml
<dependency>
    <groupId>com.gitee.digital-engine</groupId>
    <artifactId>dorive-mybatis-plus</artifactId>
    <version>4.0.3</version>
</dependency>
```

## 2. 经典长相

### 2.1 实体直接作为 POJO

```java
@AggregateRoot
@TableName("t_order")
public class Order {

    @Id
    @TableId(type = IdType.AUTO)
    private Long id;

    @Alias("order_no")
    private String orderNo;

    @Entity(repository = OrderItemRepository.class)
    @Binding(source = "orderId", target = "id")
    @TableField(exist = false)
    private List<OrderItem> items;
}
```

注意：

- 实体字段别名必须等于数据库列名。
- 如果数据库列名与默认别名不同，用 `@Alias` 指定。
- 子实体字段、计算字段加 `@TableField(exist = false)`。

### 2.2 实体与 POJO 分离

```java
@AggregateRoot
public class Order {

    @Id
    private Long id;

    @Alias("order_no")
    private String orderNo;
}
```

```java
@TableName("t_order")
public class OrderPO {

    @TableId(type = IdType.AUTO)
    private Long id;

    @TableField("order_no")
    private String orderNo;
}
```

```java
public interface OrderMapper extends BaseMapper<OrderPO> {
}
```

```java
@Repository(dataSource = OrderMapper.class)
public class OrderRepository extends MybatisPlusRepository<Order, Long> {
}
```

映射关系：

```text
数据库列 order_no
  ↔ 实体别名 order_no
  ↔ POJO 属性 orderNo
```

如果实体别名与数据库列名不一致，该字段不会参与持久化。

## 3. 声明方式

### 3.1 声明对照表

| 内容 | 声明 | 位置 | 说明 |
| --- | --- | --- | --- |
| Mapper | `extends BaseMapper<T>` 或 `extends EasyBaseMapper<T>` | Mapper 接口 | 必须是第一个泛型父接口，`T` 为具体 POJO |
| Mapper 扫描 | `@MapperScan` 或 `@Mapper` | 启动类 / Mapper 接口 | Mapper 必须注册为 Spring Bean |
| 表名 | `@TableName("t_order")` | POJO | 建议显式指定 |
| 主键 | `@TableId(value = "id", type = IdType.AUTO)` | POJO | 主键列与生成策略 |
| 列名 | `@TableField("order_no")` | POJO | 字段名转下划线即列名时可省略 |
| 非持久化字段 | `@TableField(exist = false)` | POJO | 子实体、计算字段、临时字段 |
| 仓储数据源 | `@Repository(dataSource = OrderMapper.class)` | 仓储类 | 必填 |
| 分页插件 | `MybatisPlusInterceptor` Bean | 配置类 | 默认 MySQL 方言，可覆盖 |
| 批量方法注入 | `EasySqlInjector` Bean | 配置类 | 默认自动注册 |
| SQL Runner | `mybatis-plus.global-config.enable-sql-runner` | 配置文件 | 默认 `true` |
| SQL 日志 | `mybatis-plus.configuration.log-impl` | 配置文件 | 开发环境可选 |

### 3.2 Mapper 声明

```java
public interface OrderMapper extends BaseMapper<Order> {
}
```

要求：

- Mapper 必须是 `BaseMapper<T>`（或 `EasyBaseMapper<T>`）的泛型子接口。
- 泛型 `T` 必须是具体的 POJO 类型，不能是接口或泛型变量。
- 框架只读取 Mapper **直接继承的第一个泛型接口**，所以 `BaseMapper<T>` / `EasyBaseMapper<T>` 必须放在第一位，不要把其他泛型接口放在它前面。
- Mapper 必须注册为 Spring Bean：使用 `@MapperScan` 或 `@Mapper`。

```java
@SpringBootApplication
@MapperScan("com.example.shop.order.v1.infra.mapper")
public class Application {
}
```

### 3.3 POJO 注解

#### 表名

```java
@TableName("t_order")
public class OrderPO {
}
```

建议显式指定表名，避免依赖默认类名转换规则。

#### 主键

```java
@TableId(value = "id", type = IdType.AUTO)
private Long id;
```

如果主键字段不是 `id`：

```java
@TableId(value = "order_no", type = IdType.INPUT)
private String orderNo;
```

注意：MyBatis-Plus 的 `@TableId` 和 Dorive 的 `@Id` 是两套注解：

- 实体直接作为 POJO 时，两者都要写；`@Id` 给 Dorive 用，`@TableId` 给 MyBatis-Plus 用。
- 实体与 POJO 分离时，`@Id` 写在实体上，`@TableId` 写在 POJO 上。

#### 列名

```java
@TableField("order_no")
private String orderNo;
```

如果字段名转下划线后就是列名，可以省略。

#### 非持久化字段

```java
@TableField(exist = false)
private List<OrderItem> items;
```

实体直接作为 POJO 时，所有子实体字段、临时字段都必须加 `@TableField(exist = false)`。

### 3.4 仓储绑定

```java
@Repository(dataSource = OrderMapper.class)
public class OrderRepository extends MybatisPlusRepository<Order, Long> {
}
```

`dataSource` 必须是 Mapper 类型，且该 Mapper 已被 Spring 注册；仓储的其它属性见 [仓储](04-仓储.md)。

### 3.5 分页插件

Dorive 自动注册了 MyBatis-Plus 分页插件，默认数据库类型是 MySQL：

```java
@Bean
@ConditionalOnMissingBean
public MybatisPlusInterceptor mybatisPlusInterceptor() {
    MybatisPlusInterceptor interceptor = new MybatisPlusInterceptor();
    interceptor.addInnerInterceptor(new PaginationInnerInterceptor(DbType.MYSQL));
    return interceptor;
}
```

### 3.6 SQL 注入器

`EasySqlInjector` 会自动注册，用于注入 `insertBatchSomeColumn` 方法。如果项目自定义了 `ISqlInjector`，需要继承 `EasySqlInjector`，否则批量方法可能不存在：

```java
@Bean
public EasySqlInjector easySqlInjector() {
    return new EasySqlInjector();
}
```

### 3.7 SQL 日志

开发环境可以打开 MyBatis-Plus 的 SQL 日志：

```yaml
mybatis-plus:
  configuration:
    log-impl: org.apache.ibatis.logging.stdout.StdOutImpl
```

生产环境建议使用日志框架的 DEBUG 级别，避免直接输出到控制台。

## 4. 使用方法

### 4.1 表信息解析

Dorive 依赖 MyBatis-Plus 解析出的表信息（`TableInfo`）。如果启动或构建仓储时拿不到，会报：

```text
The table info cannot be null!
```

常见原因：

| 原因 | 处理 |
| --- | --- |
| Mapper 没有注册 | 检查 `@MapperScan` 包路径或 `@Mapper` |
| Mapper 泛型不是具体类 | 改成具体 POJO |
| POJO 没有对应的表信息 | 加 `@TableName`（或确认类名与表名转换规则），并确认 Mapper 已被 MyBatis 初始化 |
| 使用了自定义 SqlSessionFactory 但未扫描 Mapper | 补充扫描配置 |

### 4.2 批量插入

#### 自动批量

Mapper 继承 `EasyBaseMapper`：

```java
public interface OrderMapper extends EasyBaseMapper<Order> {
}
```

当一次插入的实体数量 **大于等于 100** 时，Dorive 自动调用：

```java
insertBatchSomeColumn(Collection<T>)
```

小于 100 时逐条插入。

#### 强制批量

```java
DefaultContext context = new DefaultContext(Options.ALL);
context.setOption(InsertMethod.class, InsertMethod.BATCH);

orderRepository.insertList(context, orders);
```

`InsertMethod` 当前只有 `BATCH` 一个值。

### 4.3 分页

如果使用 PostgreSQL、Oracle 等数据库，请自行定义 `MybatisPlusInterceptor` Bean：

```java
@Bean
public MybatisPlusInterceptor mybatisPlusInterceptor() {
    MybatisPlusInterceptor interceptor = new MybatisPlusInterceptor();
    interceptor.addInnerInterceptor(new PaginationInnerInterceptor(DbType.POSTGRE_SQL));
    return interceptor;
}
```

自定义 Bean 会覆盖默认配置（`@ConditionalOnMissingBean`）。

### 4.4 SQL Runner

Dorive 的 `QueryMode.SQL_EXECUTE` 使用 MyBatis-Plus 的 `SqlRunner` 执行拼装后的 SQL。

`DoriveMybatisPlusConfiguration` 会在缺少配置时设置：

```properties
mybatis-plus.global-config.enable-sql-runner=true
```

如果项目显式关闭了 `enable-sql-runner`，`SQL_EXECUTE` 查询会失败。此时可以：

- 打开 `enable-sql-runner`。
- 或把查询模式改为 `STEPWISE` / `SQL_CUSTOM`。

### 4.5 更新语义

Dorive 默认使用 MyBatis-Plus 的 `updateById`：

- 只更新非空字段。
- 字段为空时不会生成 `SET` 子句。

需要把字段更新为 `null` 时，使用 `Selector`，见 [仓储](04-仓储.md)。

如果修改了 MyBatis-Plus 的全局字段策略（`FieldStrategy`），更新行为会随之变化。

### 4.6 多数据源

仓储通过 `dataSource` 指向不同 Mapper：

```java
@Repository(dataSource = OrderMapper.class)
public class OrderRepository extends MybatisPlusRepository<Order, Long> {
}

@Repository(dataSource = LogMapper.class)
public class LogRepository extends MybatisPlusRepository<Log, Long> {
}
```

注意：

- `QueryMode.SQL_EXECUTE` 使用默认数据源的 `SqlRunner`，只适合单库查询。
- `QueryMode.STEPWISE` 会分别调用各仓储的 Mapper，可以跨数据源。
- 自定义 SQL 查询使用对应 Mapper 的数据源。

### 4.7 自定义查询方法

Mapper 中声明的查询方法可以被 `@Query(method = ...)` / `@Query(countMethod = ...)` 使用。

规则：

- 方法名必须以 `select` 或 `query` 开头。
- 列表方法返回主键列表。
- 计数方法返回数字。
- 参数必须用 `@Param` 声明。
- 详细契约见 [查询对象](05-查询对象.md)。

## 5. 条件约束

- **Mapper 泛型位置固定。** 只读取直接继承的第一个泛型接口；`BaseMapper<T>` / `EasyBaseMapper<T>` 必须放在第一位，否则解析不到 POJO，报 `The class of pojo cannot be null! data source: ...`。
- **泛型必须是具体 POJO。** 不能是接口、抽象类或泛型变量；否则拿不到 `TableInfo`，报 `The table info cannot be null! data source: ...`。
- **Mapper 必须是 Spring Bean。** 未被扫描到时，构建仓储报 `The mapper cannot be null! data source: ...`。
- **实体别名必须等于数据库列名。** 不一致的字段不会参与持久化，需要用 `@Alias` 指定实际列名。
- **实体直用时必须排除非持久化字段。** 子实体、计算字段、临时字段都要加 `@TableField(exist = false)`。
- **自动批量有条件。** 只有 Mapper 继承 `EasyBaseMapper` 且一次插入数量大于等于 100 时才走 `insertBatchSomeColumn`；否则逐条插入，或通过 `InsertMethod.BATCH` 强制批量。
- **自定义 SQL 注入器要保留批量方法。** 项目自定义 `ISqlInjector` 时必须继承 `EasySqlInjector`，否则 `insertBatchSomeColumn` 不存在。
- **分页方言默认 MySQL。** 使用 PostgreSQL、Oracle 等数据库时必须自定义 `MybatisPlusInterceptor`，否则分页 SQL 方言错误。
- **`SQL_EXECUTE` 只适合单库。** 它使用默认数据源的 `SqlRunner`；跨数据源查询改用 `QueryMode.STEPWISE`。
- **`SQL_EXECUTE` 依赖 SqlRunner 开启。** 项目显式设置 `enable-sql-runner=false` 时，`SQL_EXECUTE` 查询失败。
- **更新默认忽略 `null`。** 需要把字段置空时使用 `Selector`；修改 `FieldStrategy` 会改变更新行为。
- **自定义查询方法有命名契约。** 方法名必须以 `select` / `query` 开头，列表返回主键列表、计数返回数字，参数用 `@Param` 声明。

## 6. 常见问题

| 现象 | 原因 | 处理 |
| --- | --- | --- |
| `The table info cannot be null!` | Mapper 未注册或泛型不具体 | 检查 `@MapperScan`、`@Mapper`、Mapper 泛型 |
| `The mapper cannot be null!` | `dataSource` 指向的 Mapper 不存在 | 检查 Mapper 类和扫描路径 |
| `The class of pojo cannot be null!` | Mapper 没有继承 `BaseMapper<T>`，或泛型接口不在第一位 | 把 `BaseMapper<T>` / `EasyBaseMapper<T>` 放在直接继承的第一位 |
| 批量插入没有生效 | Mapper 不是 `EasyBaseMapper`，或数量小于 100 | 继承 `EasyBaseMapper`；或设置 `InsertMethod.BATCH` |
| 分页 SQL 方言错误 | 使用了默认 MySQL 分页 | 自定义 `MybatisPlusInterceptor` |
| `SQL_EXECUTE` 报 `SqlRunner` 相关错误 | `enable-sql-runner=false` | 打开配置或改用其他查询模式 |
| 更新没有把字段置空 | 默认忽略 null | 使用 `Selector` |
| 字段写入为空 | 实体别名与列名不一致 | 用 `@Alias` 指定实际列名 |
| 多数据源查询报错 | 使用了 `SQL_EXECUTE` | 改用 `QueryMode.STEPWISE` |
| 自定义查询方法找不到 | 方法名不以 `select` / `query` 开头 | 改名 |

下一步阅读 [微应用架构](../微应用/01-微应用架构.md)。
