# Maven 构建配置

## 聚合 POM

```xml
<?xml version="1.0" encoding="UTF-8"?>
<project xmlns="http://maven.apache.org/POM/4.0.0"
         xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance"
         xsi:schemaLocation="http://maven.apache.org/POM/4.0.0 https://maven.apache.org/xsd/maven-4.0.0.xsd">
    <modelVersion>4.0.0</modelVersion>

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
        <spring-boot.version>3.5.13</spring-boot.version>
        <dorive.version>4.0.3</dorive.version>
    </properties>

    <dependencyManagement>
        <dependencies>
            <dependency>
                <groupId>org.springframework.boot</groupId>
                <artifactId>spring-boot-dependencies</artifactId>
                <version>${spring-boot.version}</version>
                <type>pom</type>
                <scope>import</scope>
            </dependency>
            <dependency>
                <groupId>com.gitee.digital-engine</groupId>
                <artifactId>dorive-launcher</artifactId>
                <version>${dorive.version}</version>
            </dependency>
        </dependencies>
    </dependencyManagement>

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
</project>
```

- 打包方式为 `pom`，只做聚合与依赖管理，`modules` 列出基础模块、每个业务模块各一行、加载模块。
- Java 17，源码与编译编码均为 UTF-8。
- 导入 Spring Boot 依赖管理，版本与 Dorive 4.0.3 使用的保持一致；`dorive-launcher` 是框架聚合依赖，引入一次即可带齐 dorive 各模块。
- `maven-compiler-plugin` 开启 `parameters`，保留方法参数名。
- `maven-jar-plugin` 的 `manifestFile` 让各模块的 `META-INF/MANIFEST.MF` 打包时写入 jar，这是模块能被解析的关键配置，子模块自动继承。

## 基础模块 POM

```xml
<?xml version="1.0" encoding="UTF-8"?>
<project xmlns="http://maven.apache.org/POM/4.0.0"
         xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance"
         xsi:schemaLocation="http://maven.apache.org/POM/4.0.0 https://maven.apache.org/xsd/maven-4.0.0.xsd">
    <modelVersion>4.0.0</modelVersion>

    <parent>
        <groupId>${organization}</groupId>
        <artifactId>${project}</artifactId>
        <version>1.0.0</version>
    </parent>

    <artifactId>${project}-base</artifactId>

    <dependencies>
        <dependency>
            <groupId>org.springframework.boot</groupId>
            <artifactId>spring-boot-starter-web</artifactId>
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
</project>
```

- 基础模块统一引入框架、Web starter 与 Lombok，业务模块和加载模块不再重复声明。
- 打包插件继承自父 POM，本模块无需再写 `build`。

## 业务模块 POM

```xml
<?xml version="1.0" encoding="UTF-8"?>
<project xmlns="http://maven.apache.org/POM/4.0.0"
         xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance"
         xsi:schemaLocation="http://maven.apache.org/POM/4.0.0 https://maven.apache.org/xsd/maven-4.0.0.xsd">
    <modelVersion>4.0.0</modelVersion>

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
</project>
```

- 业务模块只依赖基础模块，打包方式为默认 jar。

## 加载模块 POM

```xml
<?xml version="1.0" encoding="UTF-8"?>
<project xmlns="http://maven.apache.org/POM/4.0.0"
         xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance"
         xsi:schemaLocation="http://maven.apache.org/POM/4.0.0 https://maven.apache.org/xsd/maven-4.0.0.xsd">
    <modelVersion>4.0.0</modelVersion>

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
                <version>${spring-boot.version}</version>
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
</project>
```

- 每个业务模块在 `dependencies` 里各加一行。
- `repackage` 只有加载模块执行，产出可执行 jar；基础模块与业务模块保持普通 jar。
