# MyBatis 集成

Dorive 当前内置的存储实现基于 MyBatis-Plus。本文说明 Mapper、表信息、批量插入、分页、多数据源和常见错误。

## 1. 依赖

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

## 2. Mapper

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

## 3. 表信息

Dorive 通过 MyBatis-Plus 的 `TableInfoHelper` 获取表信息。启动或构建仓储时如果拿不到 `TableInfo`，会报：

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

## 4. POJO 注解

### 4.1 表名

```java
@TableName("t_order")
public class OrderPO {
}
```

建议显式指定表名，避免依赖默认类名转换规则。

### 4.2 主键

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

### 4.3 列名

```java
@TableField("order_no")
private String orderNo;
```

如果字段名转下划线后就是列名，可以省略。

### 4.4 非持久化字段

```java
@TableField(exist = false)
private List<OrderItem> items;
```

实体直接作为 POJO 时，所有子实体字段、临时字段都必须加 `@TableField(exist = false)`。

## 5. 实体直接作为 POJO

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

## 6. 实体与 POJO 分离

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

## 7. 批量插入

### 7.1 自动批量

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

### 7.2 强制批量

```java
DefaultContext context = new DefaultContext(Options.ALL);
context.setOption(InsertMethod.class, InsertMethod.BATCH);

orderRepository.insertList(context, orders);
```

`InsertMethod` 当前只有 `BATCH` 一个值。

### 7.3 SQL 注入器

`EasySqlInjector` 会自动注册，用于注入 `insertBatchSomeColumn` 方法。如果项目自定义了 `ISqlInjector`，需要继承 `EasySqlInjector`，否则批量方法可能不存在：

```java
@Bean
public EasySqlInjector easySqlInjector() {
    return new EasySqlInjector();
}
```

## 8. 分页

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

## 9. SQL Runner

Dorive 的 `QueryMode.SQL_EXECUTE` 使用 MyBatis-Plus 的 `SqlRunner` 执行拼装后的 SQL。

`DoriveMybatisPlusConfiguration` 会在缺少配置时设置：

```properties
mybatis-plus.global-config.enable-sql-runner=true
```

如果项目显式关闭了 `enable-sql-runner`，`SQL_EXECUTE` 查询会失败。此时可以：

- 打开 `enable-sql-runner`。
- 或把查询模式改为 `STEPWISE` / `SQL_CUSTOM`。

## 10. 更新语义

Dorive 默认使用 MyBatis-Plus 的 `updateById`：

- 只更新非空字段。
- 字段为空时不会生成 `SET` 子句。

需要把字段更新为 `null` 时，使用 `Selector`，见 [仓储](04-仓储.md)。

如果修改了 MyBatis-Plus 的全局字段策略（`FieldStrategy`），更新行为会随之变化。

## 11. 多数据源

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

## 12. 自定义查询方法

Mapper 中声明的查询方法可以被 `@Query(method = ...)` / `@Query(countMethod = ...)` 使用。

规则：

- 方法名必须以 `select` 或 `query` 开头。
- 列表方法返回主键列表。
- 计数方法返回数字。
- 参数必须用 `@Param` 声明。
- 详细契约见 [查询对象](05-查询对象.md)。

## 13. SQL 日志

开发环境可以打开 MyBatis-Plus 的 SQL 日志：

```yaml
mybatis-plus:
  configuration:
    log-impl: org.apache.ibatis.logging.stdout.StdOutImpl
```

生产环境建议使用日志框架的 DEBUG 级别，避免直接输出到控制台。

## 14. 常见问题

| 现象 | 原因 | 处理 |
| --- | --- | --- |
| `The table info cannot be null!` | Mapper 未注册或泛型不具体 | 检查 `@MapperScan`、`@Mapper`、Mapper 泛型 |
| `The mapper cannot be null!` | `dataSource` 指向的 Mapper 不存在 | 检查 Mapper 类和扫描路径 |
| 批量插入没有生效 | Mapper 不是 `EasyBaseMapper`，或数量小于 100 | 继承 `EasyBaseMapper`；或设置 `InsertMethod.BATCH` |
| 分页 SQL 方言错误 | 使用了默认 MySQL 分页 | 自定义 `MybatisPlusInterceptor` |
| `SQL_EXECUTE` 报 `SqlRunner` 相关错误 | `enable-sql-runner=false` | 打开配置或改用其他查询模式 |
| 更新没有把字段置空 | 默认忽略 null | 使用 `Selector` |
| 字段写入为空 | 实体别名与列名不一致 | 用 `@Alias` 指定实际列名 |
| 多数据源查询报错 | 使用了 `SQL_EXECUTE` | 改用 `QueryMode.STEPWISE` |
| 自定义查询方法找不到 | 方法名不以 `select` / `query` 开头 | 改名 |

下一步阅读 [什么是微应用架构](../微应用/01-什么是微应用架构.md)。
