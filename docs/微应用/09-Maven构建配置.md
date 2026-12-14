# Maven 构建配置

## 聚合 POM

```xml
<groupId>${organization}</groupId>
<artifactId>${project}</artifactId>
<version>1.0.0</version>
<packaging>pom</packaging>

<modules>
    <module>${project}-base</module>
    <module>${project}-${domain}</module>
    <module>${project}-launcher</module>
</modules>

<properties>
    <project.build.sourceEncoding>UTF-8</project.build.sourceEncoding>
    <maven.compiler.encoding>UTF-8</maven.compiler.encoding>
    <maven.compiler.source>17</maven.compiler.source>
    <maven.compiler.target>17</maven.compiler.target>
</properties>
```

- 打包方式为 `pom`，只做聚合与依赖管理，不产出代码。
- `modules` 列出全部模块：基础模块、每个业务模块各一行、加载模块。
- 编译级别为 Java 17，源码与编译编码均为 UTF-8。

```xml
<dependencyManagement>
    <dependencies>
        <dependency>
            <groupId>org.springframework.boot</groupId>
            <artifactId>spring-boot-dependencies</artifactId>
            <version>3.5.13</version>
            <type>pom</type>
            <scope>import</scope>
        </dependency>
        <dependency>
            <groupId>com.gitee.digital-engine</groupId>
            <artifactId>dorive-launcher</artifactId>
            <version>4.0.3</version>
        </dependency>
        <dependency>
            <groupId>com.gitee.digital-engine</groupId>
            <artifactId>dorive-module-test</artifactId>
            <version>4.0.3</version>
        </dependency>
        <dependency>
            <groupId>cn.hutool</groupId>
            <artifactId>hutool-all</artifactId>
            <version>5.8.43</version>
        </dependency>
    </dependencies>
</dependencyManagement>
```

- 通过 `spring-boot-dependencies` 导入 Spring Boot 依赖管理，版本 `3.5.13`，与 Dorive `4.0.3` 使用的版本一致。
- `dorive-launcher` 是框架聚合依赖，引入一次即可带齐 `dorive-module`、`dorive-repository` 等模块。
- `dorive-module-test` 用于测试，版本同为 `4.0.3`。
- 其余业务依赖（如 `sa-token-spring-boot3-starter` `1.44.0`、`disruptor` `3.4.4`）在父 POM 统一版本，子模块引用时不写版本。

```xml
<dependencies>
    <dependency>
        <groupId>com.gitee.digital-engine</groupId>
        <artifactId>dorive-module-test</artifactId>
        <scope>test</scope>
        <exclusions>
            <exclusion>
                <groupId>org.springframework.boot</groupId>
                <artifactId>spring-boot-starter-logging</artifactId>
            </exclusion>
        </exclusions>
    </dependency>
</dependencies>
```

- 测试依赖统一放在父 POM，`scope` 为 `test`。
- 统一排除 `spring-boot-starter-logging`，日志使用 `spring-boot-starter-log4j2`。

```xml
<build>
    <plugins>
        <plugin>
            <groupId>org.apache.maven.plugins</groupId>
            <artifactId>maven-compiler-plugin</artifactId>
            <version>3.8.1</version>
            <configuration>
                <parameters>true</parameters>
            </configuration>
        </plugin>
        <plugin>
            <groupId>org.apache.maven.plugins</groupId>
            <artifactId>maven-surefire-plugin</artifactId>
            <version>3.0.0</version>
        </plugin>
        <plugin>
            <groupId>org.apache.maven.plugins</groupId>
            <artifactId>maven-jar-plugin</artifactId>
            <version>3.0.0</version>
            <configuration>
                <archive>
                    <manifestFile>src/main/resources/META-INF/MANIFEST.MF</manifestFile>
                </archive>
            </configuration>
        </plugin>
    </plugins>
</build>
```

- `maven-compiler-plugin` 开启 `parameters`，保留方法参数名。
- `maven-jar-plugin` 的 `manifestFile` 让每个模块的 `META-INF/MANIFEST.MF` 在打包时写入 jar，这是模块能被解析的关键配置。
- 父 POM 中的插件配置对子模块生效，业务模块无需重复声明。

父 POM 还可以声明仓库，dolives 使用阿里云公共仓库：

```xml
<repositories>
    <repository>
        <id>aliyun-maven</id>
        <name>aliyun maven</name>
        <url>https://maven.aliyun.com/repository/public</url>
        <releases>
            <enabled>true</enabled>
        </releases>
        <snapshots>
            <enabled>false</enabled>
        </snapshots>
    </repository>
</repositories>
```

- `pluginRepositories` 使用同样的配置，保证插件也能从该仓库下载。

## 基础模块 POM

```xml
<parent>
    <groupId>${organization}</groupId>
    <artifactId>${project}</artifactId>
    <version>1.0.0</version>
</parent>
<artifactId>${project}-base</artifactId>

<dependencies>
    <dependency>
        <groupId>org.springframework.boot</groupId>
        <artifactId>spring-boot-starter</artifactId>
        <exclusions>
            <exclusion>
                <groupId>org.springframework.boot</groupId>
                <artifactId>spring-boot-starter-logging</artifactId>
            </exclusion>
        </exclusions>
    </dependency>
    <dependency>
        <groupId>org.springframework.boot</groupId>
        <artifactId>spring-boot-starter-web</artifactId>
        <exclusions>
            <exclusion>
                <groupId>org.springframework.boot</groupId>
                <artifactId>spring-boot-starter-logging</artifactId>
            </exclusion>
        </exclusions>
    </dependency>
    <dependency>
        <groupId>org.springframework.boot</groupId>
        <artifactId>spring-boot-starter-log4j2</artifactId>
    </dependency>
    <dependency>
        <groupId>com.gitee.digital-engine</groupId>
        <artifactId>dorive-launcher</artifactId>
    </dependency>
    <dependency>
        <groupId>org.projectlombok</groupId>
        <artifactId>lombok</artifactId>
    </dependency>
</dependencies>
```

- 基础模块负责引入框架与公共依赖：`dorive-launcher`、Spring Boot 各 starter、日志、数据库驱动、Lombok、工具库等。
- Lombok 由基础模块引入，父 POM 不设全局 `provided`。
- 引入带日志的 starter 时排除 `spring-boot-starter-logging`，统一使用 log4j2。
- 业务模块与加载模块依赖基础模块即可获得上述能力，不必重复引入。

基础模块在自己的 POM 中显式声明 `maven-jar-plugin` 并指定 `manifestFile`，配置与父 POM 相同（见聚合 POM 片段）。

## 业务模块 POM

```xml
<parent>
    <groupId>${organization}</groupId>
    <artifactId>${project}</artifactId>
    <version>1.0.0</version>
</parent>
<artifactId>${project}-${domain}</artifactId>

<dependencies>
    <dependency>
        <groupId>${organization}</groupId>
        <artifactId>${project}-base</artifactId>
        <version>${project.version}</version>
    </dependency>
</dependencies>
```

- 业务模块只依赖基础模块，不依赖其他业务模块。
- 需要的基础服务、数据对象、事件对象都来自基础模块的契约包。
- 业务库（如 `sa-token-spring-boot3-starter`）按模块需要引入，版本由父 POM 统一管理。
- 打包方式保持默认 jar，继承父 POM 的 `maven-jar-plugin`，不需要额外的打包插件。

## 加载模块 POM

```xml
<parent>
    <groupId>${organization}</groupId>
    <artifactId>${project}</artifactId>
    <version>1.0.0</version>
</parent>
<artifactId>${project}-launcher</artifactId>

<dependencies>
    <dependency>
        <groupId>${organization}</groupId>
        <artifactId>${project}-base</artifactId>
        <version>${project.version}</version>
    </dependency>
    <dependency>
        <groupId>${organization}</groupId>
        <artifactId>${project}-${domain}</artifactId>
        <version>${project.version}</version>
    </dependency>
</dependencies>

<build>
    <plugins>
        <plugin>
            <groupId>org.springframework.boot</groupId>
            <artifactId>spring-boot-maven-plugin</artifactId>
            <version>3.5.13</version>
            <executions>
                <execution>
                    <id>repackage</id>
                    <goals>
                        <goal>repackage</goal>
                    </goals>
                </execution>
            </executions>
        </plugin>
    </plugins>
</build>
```

- 加载模块依赖基础模块与全部业务模块，每个 `${domain}` 一行。
- `spring-boot-maven-plugin` 的 `repackage` 负责打成可执行 jar，版本与 Spring Boot 保持一致。
- 只有加载模块执行 `repackage`，基础模块与业务模块保持普通 jar，避免模块被再次打包成可执行包。

## 模块定义文件与 classpath.idx

- `MANIFEST.MF` 与 `classpath.idx` 都放在 `src/main/resources/META-INF/` 下，Maven 默认资源拷贝会把它们带到 `target/classes/META-INF/`。
- 父 POM 与基础模块均声明 `maven-jar-plugin` 的 `manifestFile`，负责把清单写入 jar。
- `classpath.idx` 不需要打包配置，仅在本地运行、启动类位于 `target/classes/` 时被读取，打包进 jar 不生效，规则见 [动态链接文件](08-动态链接文件.md)。
- 清单的内容与属性见 [模块定义文件](07-模块定义文件.md)。
