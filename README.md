<h1 align="center">Dorive</h1>
<h3 align="center">轻量化、渐进式的微应用开发框架</h3>

<p align="center">
  <img src="https://img.shields.io/badge/JDK-17%2B-orange" alt="JDK">
  <img src="https://img.shields.io/badge/Spring%20Boot-3.5.x-brightgreen" alt="Spring Boot">
  <img src="https://img.shields.io/badge/version-4.0.3-blue" alt="Version">
  <img src="https://img.shields.io/badge/license-Apache--2.0-blue" alt="License">
</p>

<hr/>

## 项目简介

**Dorive** 是一个面向复杂业务系统的**领域驱动（DDD）Java 框架**，定位为**轻量化、渐进式的微应用开发框架**。项目采用 Maven 多模块工程组织，基于 Spring Boot 生态，以**模块化**与**领域建模**为核心，为业务系统提供从数据访问、聚合持久化、查询对象到模块边界治理的一体化基础设施。

复杂系统在长期迭代中往往会逐渐**僵化**与**腐化**：模块边界被侵蚀、业务逻辑散落在 Service 与 SQL 中、领域模型退化为贫血的数据库映射、配置与请求路径相互冲突、历史代码难以安全重构。Dorive 并不要求团队一次性完成架构改造，而是提供一组可以**按需引入、逐步落地**的能力，让系统在持续演进中保持清晰的边界与可理解的模型。

> 微应用：以业务领域为边界、可独立开发与测试的模块单元。多个微应用可以按需装配到同一个进程内应用，在获得模块化收益的同时，避免过早引入分布式复杂度。

## 为什么需要 Dorive

| 复杂系统的典型问题 | Dorive 的应对方式 |
| --- | --- |
| 业务逻辑散落在 Service、SQL、Controller 中，模型贫血 | 通过 `@AggregateRoot`、`@Entity`、`@Field`、`@Binding` 等注解建立实体、聚合、字段与关联的显式模型 |
| 表结构变化直接冲击业务代码 | 仓储与实体工厂隔离领域模型和持久化对象，字段别名、映射表达式、值转换器可独立配置 |
| 查询 SQL 泛滥，分页、连表、计数各写一套 | 使用 `@Query` / `@QueryField` 声明查询对象，由框架统一生成查询、连表、分页与计数 |
| 模块边界依赖约定，容易被跨模块调用破坏 | 模块元数据、导出规则与注入校验在启动期约束跨模块依赖 |
| 历史项目改造成本高，无法整体重构 | 支持从单个实体、单个仓储开始接入；Java Agent 可在不改启动代码的情况下启用模块化 |
| 多模块配置项、请求路径占位符相互冲突 | 模块配置自动加模块前缀，模块内占位符自动绑定模块属性命名空间 |
| 重复的 CRUD、响应封装、唯一性校验 | 提供 `BaseService`、`ResObject`、`Validator` 等 Web 层通用能力 |

## 核心特性

### 声明式领域建模

- `@AggregateRoot` / `@Entity` 定义聚合根、实体以及聚合内的子实体
- `@Id`、`@Field`、`@Alias`、`@ValueObject` 描述主键、字段、列别名与值对象
- `@Binding` / `@Bindings` 描述父子实体之间的字段绑定，支持字面值、目标字段、SpEL 表达式与自定义加工器
- `@UniqueConstraint`、`@OrderBy` 等注解沉淀通用约束与排序语义
- 模型定义在启动期被解析为实体元素（`EntityElement`）与仓储项（`RepositoryItem`），供持久化、查询、绑定复用
- 领域术语可以直接映射为实体、字段、查询对象与模块名称，降低产品、开发、测试之间的沟通歧义

### 面向整洁架构

- 领域模型通过注解与元数据表达，核心契约集中在 `dorive-base`，不绑定具体 Web 框架
- 仓储、实体工厂、查询执行器构成可替换的基础设施适配层，持久化细节不直接侵入领域模型
- 当前提供 MyBatis / MyBatis-Plus 技术栈的持久化实现，业务代码面向仓储契约编程
- 领域对象可通过独立的持久化对象与实体工厂完成映射，降低表结构变化对业务代码的冲击
- 模块化进一步约束跨模块依赖，减少技术细节与局部变更对外部的影响

### 聚合持久化

- 一个聚合对应一个根仓储与若干子仓储，仓储上下文统一协调聚合内的持久化
- 对聚合根执行 `insert`、`update`、`insertOrUpdate`、`delete` 时，按绑定关系处理聚合内的子实体
- 支持按条件批量更新、按条件删除、分页查询、计数查询与批量写入
- 通过 `Options.ROOT`、`Options.ALL`、`Options.NONE` 控制参与本次操作的仓储范围

### 仓储抽象

- `Repository`、`GenericRepository`、`ListableRepository`、`QueryRepository` 分层定义数据访问契约
- `dorive-mybatis-plus` 提供基于 MyBatis-Plus 的仓储实现，复用 Mapper、表信息、分页拦截器与批量插入能力
- 支持通过实体中的静态 `ref` 字段注入仓储引用（`Ref` / `RefObj`），便于实体侧访问仓储并缓解循环依赖
- 支持派生仓储（`@Repository(derived = ...)`）按实体类型委托执行

### 查询对象

- `@Query` 标记查询对象，`@QueryField` 将查询字段映射到聚合内任意实体的字段、路径或运算符
- 查询对象统一支持 `sortBy`、`order`、`page`、`limit` 等通用字段（字段名可配置）
- 提供三种查询模式：
  - `STEPWISE`：按聚合层级分步查询，再在内存中完成连接与装配
  - `SQL_EXECUTE`：根据查询字段与绑定关系生成带 `LEFT JOIN` 的 SQL，先查主键再装载实体
  - `SQL_CUSTOM`：将查询委托给 Mapper 中声明的自定义方法
- 未显式指定模式时，存在自定义查询方法则使用 `SQL_CUSTOM`，否则默认使用 `SQL_EXECUTE`

### 实体工厂与值转换

- `EntityFactory` 负责领域实体与持久化对象之间的序列化、反序列化与字段映射
- 支持 JSON、Map、数组等值转换器，以及自定义 `TypeAdapter`、`ValueConverter`
- 字段别名默认按驼峰转下划线生成，也可通过 `@Field(alias = ...)` 或映射表达式覆盖

### 绑定、连接与事件

- `Binder` 支持强绑定、弱绑定、值路由、值过滤等绑定类型，表达式加工默认使用 SpEL
- `EntityJoiner` / `CollectionJoiner` 提供内存结果连接与集合合并能力
- 仓储与执行器可发布 `Insert`、`Update`、`Delete` 事件，默认对接 Spring `ApplicationEventPublisher`
- `@Repository(events = @Event(...))` 支持声明事件源、目标事件类型与自定义发布器

### 模块化运行时

- 通过 `META-INF/MANIFEST.MF` 中的 `X-Module-*` 元数据声明模块
- 启动期解析所有模块，校验 `Requires` / `Provides`，并收集模块扫描包
- 跨模块依赖注入受 `X-Module-Exports` 约束，违规注入在启动期直接失败
- 模块配置属性自动加上 `<模块名>.<版本>.` 前缀，模块内占位符自动绑定该命名空间
- 模块内 Bean 默认以全限定类名命名，依赖注入优先同模块 Bean，其次选择已导出的 Bean
- 模块以独立构件形式存在，可按需装配、替换或移除
- 支持通过 `META-INF/classpath.idx` 在开发期加载模块与 Maven 依赖路径

### 渐进式落地

- 可以只引入仓储与 MyBatis-Plus 实现，先统一数据访问
- 可以只对核心域使用聚合建模，其余模块保持原有分层
- 可以在不修改 `SpringApplication.run` 的情况下，通过 `dorive-module-agent` 启用模块化启动
- 模块化测试可通过 `dorive-module-test` 复用模块装配逻辑

### 轻量依赖

- 核心仅依赖 Spring Boot、Hutool、commons-lang3、Lombok 等少量基础组件
- MyBatis-Plus 相关依赖为可选能力，不使用持久化模块时无需引入
- `dorive-launcher` 仅作为聚合装配入口，各模块可独立按需引入

## 核心概念

| 概念 | 说明 |
| --- | --- |
| 实体（Entity） | 使用 `@Entity` 或 `@AggregateRoot` 标记的领域对象；根实体对应聚合入口，字段上的 `@Entity` 表示聚合内子实体 |
| 聚合（Aggregate） | 由聚合根与子实体组成的持久化边界；对聚合根的操作可按绑定关系级联到子实体 |
| 字段（Field） | 使用 `@Field`、`@Id`、`@Alias` 描述；支持主键、列别名、映射表达式与转换器 |
| 值对象（Value Object） | 使用 `@ValueObject` 标记，通过转换器与持久化字段互转 |
| 绑定（Binding） | 描述子实体字段、字面值与父实体字段之间的关系，支持表达式和自定义 `Processor` |
| 仓储（Repository） | 使用 `@Repository` 声明数据源、实体工厂、事件、派生仓储与查询对象 |
| 仓储上下文（RepositoryContext） | 管理根仓储与子仓储、执行器、绑定器、查询执行器的运行时容器 |
| 查询对象（Query Object） | 使用 `@Query` 与 `@QueryField` 声明的查询参数模型 |
| 选项（Options） | 控制操作范围的匹配器集合，内置 `ROOT`、`ALL`、`NONE` |
| 实体工厂（EntityFactory） | 领域实体与持久化对象之间的映射与值转换组件 |
| 模块（Module） | 以 MANIFEST 元数据声明的业务单元，具备导出、依赖、配置与扫描包边界 |

## 架构与模块

### 分层架构

```text
┌──────────────────────────────────────────────────────────────────────┐
│                          dorive-launcher                             │
│       自动配置 · 仓储上下文装配 · MyBatis-Plus 仓储构建 · 聚合依赖     │
└───────────────┬──────────────────────────────────┬───────────────────┘
                │                                  │
   ┌────────────▼─────────────┐       ┌────────────▼─────────────────┐
   │  Web 接入                 │       │  模块化运行时                 │
   │  dorive-web              │       │  dorive-module               │
   │  dorive-webmvc           │       │  dorive-module-agent         │
   │                          │       │  dorive-module-test          │
   └────────────┬─────────────┘       └────────────┬─────────────────┘
                │                                  │
   ┌────────────▼──────────────────────────────────▼─────────────────┐
   │                    领域与查询运行时                               │
   │  dorive-definition · dorive-binder · dorive-joiner              │
   │  dorive-factory · dorive-query · dorive-executor · dorive-event │
   └───────────────────────────────┬─────────────────────────────────┘
                                   │
   ┌───────────────────────────────▼─────────────────────────────────┐
   │                        持久化抽象                                │
   │  dorive-repository · dorive-mybatis · dorive-mybatis-plus       │
   └───────────────────────────────┬─────────────────────────────────┘
                                   │
   ┌───────────────────────────────▼─────────────────────────────────┐
   │              dorive-base：契约、注解、元模型与通用对象           │
   └─────────────────────────────────────────────────────────────────┘
```

### 模块说明

| 模块 | 职责 |
| --- | --- |
| `dorive-base` | 核心契约与元模型：领域注解、执行器/仓储/查询/事件/绑定/工厂 API，以及 `Example`、`Page`、`Context`、`Options` 等通用对象 |
| `dorive-definition` | 实体定义、查询定义与类型解析，负责把注解解析为运行时元数据 |
| `dorive-binder` | 实体字段绑定：强绑定、弱绑定、值路由、值过滤，支持 SpEL 与自定义加工器 |
| `dorive-joiner` | 内存结果连接：实体连接器、集合连接器与键生成策略 |
| `dorive-factory` | 领域实体与持久化对象的序列化、反序列化、字段映射与值转换 |
| `dorive-query` | 查询对象解析与查询执行策略，包括分步查询、SQL 连表查询与自定义查询 |
| `dorive-executor` | 执行器编排：仓储、工厂、联合与 `Example` 执行器，以及实体、条件、操作处理器 |
| `dorive-event` | 仓储事件与执行器事件模型，并适配 Spring 事件发布机制 |
| `dorive-repository` | 仓储抽象与仓储上下文，协调聚合内根仓储、子仓储、执行器与引用注入 |
| `dorive-mybatis` | MyBatis 风格的查询片段解析与执行，包括表、连接、条件、选择列与计数查询 |
| `dorive-mybatis-plus` | 基于 MyBatis-Plus 的持久化实现、分页配置、批量插入与 SQL 辅助能力 |
| `dorive-module` | 模块运行时：MANIFEST 解析、模块边界校验、模块配置前缀、模块 Bean 命名与模块化启动 |
| `dorive-module-agent` | Java Agent（ByteBuddy），拦截 `SpringApplication.run` 与 Spring Boot 测试上下文引导，实现零改动模块化 |
| `dorive-module-test` | 模块化测试上下文加载器，便于在测试中复用模块装配 |
| `dorive-web` | Web 层通用能力：`BaseService`、`ResObject`、唯一约束校验、版本 Banner |
| `dorive-webmvc` | Spring MVC 集成：模块化请求路径占位符、日期参数绑定 |
| `dorive-launcher` | 启动装配器：自动配置、仓储上下文构建、MyBatis-Plus 仓储构建，聚合全部模块 |

### 模块元数据

模块通过 `src/main/resources/META-INF/MANIFEST.MF` 声明，支持的主要属性如下：

| 属性 | 说明 |
| --- | --- |
| `X-Module-Organization` / `X-Module-Project` | 组织与项目标识，参与模块包名推导 |
| `X-Module-Domain` / `X-Module-Subdomain` | 领域与子域标识，参与模块包名推导 |
| `X-Module-Name` / `X-Module-Version` | 模块名与版本，决定模块标识及配置属性前缀 |
| `X-Module-Type` | 模块类型，`base`、`biz`、`launcher` 决定启动装配顺序 |
| `X-Module-Exports` | 对外导出的类（Ant 风格类名匹配），是跨模块注入的唯一出口 |
| `X-Module-Requires` / `X-Module-Provides` | 模块能力声明，启动期校验需求是否被满足 |
| `X-Module-Configs` / `X-Module-Profiles` | 模块配置文件与激活的 Profile |
| `X-Module-Table-Prefix` / `X-Module-Request-Prefix` | 模块表前缀与请求前缀元数据 |

模块边界规则：

- 同模块内的类可以直接注入
- 子模块可以引用父模块（子模块名以 `父模块名-` 或 `父模块名_` 开头）
- 跨模块注入的目标类必须命中目标模块的 `X-Module-Exports`
- 不满足上述规则的注入会在启动期抛出 `BeanCreationException`

## 快速开始

### 环境要求

- JDK 17 及以上
- Maven 3.x
- Spring Boot 3.5.x（项目依赖管理使用 `spring-boot-dependencies:3.5.13`）
- 使用持久化能力时需要 MyBatis-Plus 3.5.13

### 构建项目

```bash
git clone https://gitee.com/digital-engine/dorive.git
cd dorive
mvn clean install -DskipTests
```

### 引入依赖

```xml
<properties>
    <dorive.version>4.0.3</dorive.version>
</properties>

<dependencies>
    <dependency>
        <groupId>com.gitee.digital-engine</groupId>
        <artifactId>dorive-launcher</artifactId>
        <version>${dorive.version}</version>
    </dependency>
</dependencies>
```

`dorive-launcher` 是聚合装配入口，引入后会获得自动配置与默认运行时。也可以按需只引入 `dorive-repository`、`dorive-mybatis-plus` 等具体模块。

### 定义领域模型

```java
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.gitee.dorive.base.v1.definition.annotation.*;
import java.math.BigDecimal;
import java.util.List;

@AggregateRoot
@TableName("t_order")
public class Order {

    @Id
    private Long id;

    @Field
    private String orderNo;

    @Field
    private BigDecimal amount;

    @TableField(exist = false)
    @Entity
    @Binding(source = "orderId", target = "id")
    private List<OrderItem> items;
}

@Entity
@TableName("t_order_item")
public class OrderItem {

    @Id
    private Long id;

    @Field
    private Long orderId;

    @Field
    private String productName;

    @Field
    private Integer quantity;
}
```

约定与说明：

- 主键字段默认识别为 `id`，也可通过 `@Id` 显式指定
- 字段别名默认按驼峰转下划线生成，例如 `orderNo` 映射为 `order_no`
- `@Binding(source = "orderId", target = "id")` 表示子实体的 `orderId` 绑定到根实体的 `id`
- 聚合内的每个子实体都需要有对应的仓储声明
- 示例为便于演示，直接将领域实体作为 MyBatis-Plus 持久化对象，因此使用 `@TableField(exist = false)` 排除非持久化字段；若使用独立的持久化对象，则无需该注解，由实体工厂完成映射

### 声明仓储

```java
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.gitee.dorive.base.v1.definition.annotation.Repository;
import com.gitee.dorive.repository.v1.impl.repository.MybatisPlusRepository;

@Repository(dataSource = OrderMapper.class, queries = OrderQuery.class)
public class OrderRepository extends MybatisPlusRepository<Order, Long> {
}

@Repository(dataSource = OrderItemMapper.class)
public class OrderItemRepository extends MybatisPlusRepository<OrderItem, Long> {
}

public interface OrderMapper extends BaseMapper<Order> {
}

public interface OrderItemMapper extends BaseMapper<OrderItem> {
}
```

MyBatis-Plus Mapper 仍需按常规方式注册，例如在启动类上使用 `@MapperScan`，或在 Mapper 接口上使用 `@Mapper`。

当领域实体与数据库表结构不一致时，可通过 `@Repository(factory = ...)`、`@Repository(serializer = ...)`、`@Repository(deserializer = ...)` 指定实体工厂，由框架完成领域模型与持久化对象之间的转换。

### 定义查询对象

```java
import com.gitee.dorive.base.v1.definition.annotation.Query;
import com.gitee.dorive.base.v1.definition.annotation.QueryField;
import java.math.BigDecimal;

@Query
public class OrderQuery {

    @QueryField(operator = "LIKE")
    private String orderNo;

    @QueryField(field = "amount", operator = ">=")
    private BigDecimal minAmount;

    @QueryField(path = "/items", field = "productName")
    private String productName;

    private String sortBy;

    private String order;

    private Integer page;

    private Integer limit;
}
```

- `path` 指向聚合内的仓储访问路径，`/` 表示根实体，`/items` 表示 `items` 子实体
- `field` 不填时默认使用查询对象的字段名
- `sortBy`、`order`、`page`、`limit` 为通用查询字段，名称可在 `@Query` 中调整

### 编写服务与接口

```java
import com.gitee.dorive.web.v1.impl.service.BaseService;
import org.springframework.stereotype.Service;

@Service
public class OrderService extends BaseService<Order, OrderQuery> {
}
```

```java
import com.gitee.dorive.base.v1.executor.api.Options;
import com.gitee.dorive.base.v1.executor.entity.qry.Page;
import com.gitee.dorive.web.v1.entity.ResObject;
import jakarta.annotation.Resource;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/orders")
public class OrderController {

    @Resource
    private OrderService orderService;

    @GetMapping
    public ResObject<Page<Order>> page(OrderQuery query) {
        return ResObject.success(orderService.page(Options.ROOT, query));
    }
}
```

`BaseService` 提供 `add`、`addBatch`、`edit`、`editBatch`、`delete`、`list`、`page` 等方法，并基于 `@UniqueConstraint` 做唯一性校验。需要同时装载聚合内子实体时，可将 `Options.ROOT` 改为 `Options.ALL`。

### 启动应用

普通 Spring Boot 启动即可使用领域建模、仓储与查询能力：

```java
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class Application {

    public static void main(String[] args) {
        SpringApplication.run(Application.class, args);
    }
}
```

需要启用模块化运行时，可改用：

```java
import com.gitee.dorive.module.v1.impl.SpringModularApplication;

SpringModularApplication.run(Application.class, args);
```

或不修改启动代码，通过 Java Agent 启用：

```bash
java -javaagent:dorive-module-agent-4.0.3.jar -jar app.jar
```

Agent 会拦截 `SpringApplication.run` 与 Spring Boot 测试上下文引导，使既有应用与测试自动进入模块化装配流程。

### 声明一个模块（可选）

在模块工程的 `src/main/resources/META-INF/MANIFEST.MF` 中声明：

```text
Manifest-Version: 1.0
X-Module-Organization: com.example
X-Module-Project: shop
X-Module-Domain: order
X-Module-Name: shop-order
X-Module-Version: v1
X-Module-Type: biz
X-Module-Exports: com.example.shop.order.api.**
X-Module-Configs: application-order.yml
```

约定：

- 模块包名为 `organization.project.domain[.subdomain].version`，例如 `com.example.shop.order.v1`
- 若存在 `<模块包名>.Application`，模块化启动时会自动装配
- 模块配置文件中的属性会自动加上 `shop-order.v1.` 前缀
- 只有 `X-Module-Exports` 命中的类型才能被其他模块注入

## 渐进式落地路径

| 阶段 | 引入能力 | 主要收益 |
| --- | --- | --- |
| 1. 统一数据访问 | `dorive-repository` + `dorive-mybatis-plus` | 统一仓储接口、分页、批量与计数查询 |
| 2. 领域建模 | `@AggregateRoot`、`@Entity`、`@Field`、`@Binding` | 聚合持久化、父子实体绑定、模型显式化 |
| 3. 声明式查询 | `@Query`、`@QueryField` | 复杂查询从散落 SQL 收敛为查询对象 |
| 4. 模块化治理 | `dorive-module`、`dorive-module-agent` | 模块边界、导出规则、配置隔离、零改动接入 |
| 5. Web 通用层 | `dorive-web`、`dorive-webmvc` | 通用服务、统一响应、唯一性校验、参数绑定 |

每个阶段都可以独立停下并投入使用，不要求一次性完成全部改造。

## 版本与环境

| 项目 | 要求 |
| --- | --- |
| 当前版本 | `4.0.3` |
| JDK | 17+ |
| Spring Boot | 3.5.x（依赖管理 BOM `3.5.13`） |
| MyBatis-Plus | 3.5.13（使用 `dorive-mybatis-plus` 时） |
| Maven | 3.x |
| 开源许可证 | Apache License 2.0 |

Maven 坐标：

```xml
<groupId>com.gitee.digital-engine</groupId>
<artifactId>dorive-*</artifactId>
<version>4.0.3</version>
```

## 文档与示例

- 项目文档：[dorive-docs](https://gitee.com/digital-engine/dorive-docs)
- 示例工程：[dorive-example](https://gitee.com/digital-engine/dorive-example)
- 源码仓库：[Gitee · dorive](https://gitee.com/digital-engine/dorive)

## 贡献

欢迎提交 Issue 与 Pull Request。

1. Fork 仓库并创建特性分支，例如 `feature/query-mode`
2. 保持代码风格与现有模块一致，新增源文件保留 Apache-2.0 许可头
3. 为新增或修改的行为补充测试
4. 提交前执行 `mvn test`
5. 在 Pull Request 中说明变更背景、实现方式与影响范围

## 反馈

提交问题时请说明：

- 正在使用的 JDK 版本
- Dorive 版本
- 相关依赖（Spring Boot、MyBatis-Plus 等）版本
- 最小可复现步骤或示例工程

反馈地址：[Gitee Issues](https://gitee.com/digital-engine/dorive/issues)

## 许可证

本项目基于 [Apache License 2.0](https://www.apache.org/licenses/LICENSE-2.0) 开源，详见 [LICENSE](LICENSE)。

Copyright 2026 Digital Engine
