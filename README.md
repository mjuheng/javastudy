# javastudy

Java 学习仓库，包含通用工具、Spring 工具、框架机制实验和中间件联调示例。

## 模块分类

| 模块 | 职责 | 代码边界 | 启动入口 | 默认端口 |
| --- | --- | --- | --- | --- |
| `java-toolbox` | Java / Spring 工具与第三方库示例 | 通用工具与 Spring、Servlet、MyBatis 工具按功能分包；示例独立存放 | `com.huangch.cloud.BootApplication` | `8080` |
| `spring-lab` | Spring 机制与中间件实验服务 | 依赖容器生命周期、配置、数据库、对象存储等完整运行环境 | `com.huangch.BaseApplication` | `8081` |
| `cloud-gateway` | 微服务网关实验 | 路由、服务发现、过滤器和两个服务的联调入口 | `com.huangch.GatewayApplication` | `8000` |
| `zyaud` | 独立学习模块 | 独立维护，不纳入上述模块的代码整理范围 | 按模块自身代码使用 | — |

### 模块依赖

```text
javastudy                    Maven 父工程：模块聚合、依赖版本管理
├── java-toolbox             Java / Spring 工具与示例服务
├── spring-lab               Spring 与中间件实验服务
├── cloud-gateway            网关实验服务
└── zyaud                    独立模块
```

`cloud-gateway` 通过 HTTP 或服务发现访问后端服务，不以 Maven 模块依赖的方式引入后端服务。

三个服务模块之间没有 Maven 模块依赖，公共依赖版本由父工程管理。

## 代码索引

### java-toolbox：Java / Spring 工具与示例

源码根目录：`java-toolbox/src/main/java`。

通用工具包前缀：`com.huangch.cloud.utils`。

#### 不依赖 Spring 的工具

| 包 | 内容 | 主要入口 |
| --- | --- | --- |
| `clz` | 动态生成类、修改方法 | `ClassUtils` |
| `date` | 日期转换与日期计算 | `DateUtils` |
| `enums` | 编码与名称枚举约定 | `BaseCodeNameEnum` |
| `excel` | Excel 导出、单元格操作 | `EasyExcelUtils`、`ExcelUtils` |
| `excel.easyexcel` | Excel 校验注解、写入处理器、读取监听器 | `ExcelValid`、`DropdownSheetWriteHandler`、`SheetTextCellStyleHandler`、`EasyExcelListener` |
| `expression` | Aviator 表达式计算 | `ExpressionUtils` |
| `file` | 文件与 ZIP 压缩处理 | `FileUtils`、`ZipUtils` |
| `http` | HTTP 请求封装 | `HttpUtils`、`OkHttpUtils` |
| `id` | 分布式 ID 与雪花算法 | `IdWorker`、`SnowflakeIdGeneratorUtils` |
| `queue` | 延迟任务队列 | `DelayQueueUtils` |
| `retry` | 同步重试 | `RetryUtils` |
| `tree` | 树构建、遍历、过滤 | `TreeUtils` |
| `valid` | Bean Validation 校验 | `ValidateUtils` |

#### Spring / Web 工具

| 包 | 内容 | 主要入口 |
| --- | --- | --- |
| `event` | Spring 泛型事件 | `BaseEvent` |
| `mybatis` | MyBatis-Plus 查询与 Service 扩展 | `MybatisPlusUtils`、`ServiceExtImpl` |
| `office` | Web Excel 模板、Word 与文档转换 | `ExcelTemplateUtils`、`WordUtils`、`ExcelValidTypeEnum` |
| `servlet` | Servlet 响应处理 | `ServletUtils` |
| `thread` | Spring 管理的线程池监控 | `ThreadPoolMonitor` |

演示包前缀：`com.huangch.cloud.examples`。

| 包 | 内容 |
| --- | --- |
| `bytebuddy` | `ByteButtyUtils` 字节码增强示例及 `IUserService`、`UserServiceImpl` 示例目标 |
| `excel` | `User` Excel 示例数据模型 |
| `event` | `BaseEventListener` 事件监听示例 |
| `web` | `DemoController` 文件上传接口示例：`POST /demo`，文件字段为 `file` |

测试目录：`java-toolbox/src/test/java`。`CollectionsTest` 验证集合相等性，`BaseToolsTest` 验证日期转换和重试行为；均不启动 Spring。`BootTest` 为需要 Spring 上下文的手工实验测试，单独按需运行。

配置文件：`java-toolbox/src/main/resources/application.yml`、`logback.xml`。服务名为 `java-toolbox`。

`BootApplication` 排除 JDBC 数据源自动配置。`ThreadPoolMonitor` 的定时采集方法依赖 Spring 调度能力，启用定时采集时需要配置 `@EnableScheduling`。`WordUtils` 在 Bean 初始化时加载 Aspose License，运行 Spring 上下文前需提供有效的授权初始化实现。

### spring-lab：Spring 机制与中间件实验

源码根包：`com.huangch`。

| 包 | 内容 | 主要入口 |
| --- | --- | --- |
| `base` | 学生模型、Mapper、Service，以及 Feign 文件下载示例 | `Student`、`StudentMapper`、`StudentService`、`DemoController` |
| `dynamicDatasource` | 动态数据源、多数据源事务、MyBatis-Plus 配置 | `DynamicDataSource`、`DynamicDataSourceConfig`、`MultiDataSourceTransaction` |
| `dynamicRequest` | 运行时注册和注销 Spring MVC 路由 | `DynamicRequestController`、`DynamicRequestService` |
| `minio` | MinIO 客户端配置、文件接口、Servlet 辅助方法 | `MinioConfig`、`MinioUtils`、`MinioController` |
| `rocketmq` | 批量发送与读取、事务消息、等级延迟消息；独立 main 入口 | `BatchMessageConsumerDemo`、`TransactionMessageProducerDemo`、`DelayMessageProducerDemo` |
| `websocket` | WebSocket 连接与会话管理 | `WebSocketConfig`、`WebSocketCenter`、`ClientSocketChannel` |

配置文件：`spring-lab/src/main/resources/bootstrap.yml`。服务名为 `spring-lab`。

| 配置项 | 本地实验环境 |
| --- | --- |
| MySQL 主库 | `localhost:3306/javastudy` |
| MySQL 从库 | `localhost:3306/javastudy_copy` |
| MinIO | `localhost:9000`；桶名由 `minio.bucket-name` 指定 |
| Nacos | `127.0.0.1:8848`；该服务默认关闭注册与配置中心 |
| Feign 文件服务 | `spring.feign.url.ns-base` 配置对应服务地址 |
| 私有依赖 | `com.zyaud.ns:zjj-ns-base-client`、`com.zyaud.fzhx:fzhx-starter-web`，需要本地缓存或可访问的私服 |

运行前准备数据库、表结构、MinIO 桶和对应服务配置。配置中的账号、口令与服务地址仅用于本地实验，实际使用时通过环境变量或本地配置覆盖，不提交真实凭据。

`spring-lab/src/test/java/BootTest.java` 是需要完整 Spring 环境的手工实验入口，不作为纯工具单元测试运行。

### RocketMQ demo

源码包：`spring-lab/src/main/java/com/huangch/rocketmq`。使用 `rocketmq-client:5.5.1` 原生 Remoting 客户端；所有入口直接运行 `main`，不启动 `BaseApplication`，运行时不依赖 MySQL、MinIO 或 Nacos。模块构建仍需解析其 Maven 依赖。

#### 环境准备

- 启动 RocketMQ NameServer 和 Broker，示例使用 RocketMQ 5.x Broker。
- NameServer 默认地址为 `127.0.0.1:9876`，可通过环境变量 `ROCKETMQ_NAMESRV_ADDR` 覆盖；多个地址以分号分隔。
- 客户端还需能访问 Broker 注册到 NameServer 的地址。使用 Docker 或远程 Broker 时，确认广播地址和映射端口可达，仅开放 `9876` 不足以收发消息。
- 以下建 Topic 命令在 RocketMQ 安装目录执行（Shell 示例）；将 `127.0.0.1:10911` 替换为实际 Broker 地址。

```shell
sh bin/mqadmin updateTopic -n 127.0.0.1:9876 -b 127.0.0.1:10911 -t StudyBatchTopic -a '+message.type=NORMAL'
sh bin/mqadmin updateTopic -n 127.0.0.1:9876 -b 127.0.0.1:10911 -t StudyTransactionTopic -a '+message.type=TRANSACTION'
sh bin/mqadmin updateTopic -n 127.0.0.1:9876 -b 127.0.0.1:10911 -t StudyDelayTopic -a '+message.type=DELAY'
```

IDEA 中对下列类运行 `main`，参数填写到 Run Configuration 的 Program arguments。需要修改 NameServer 时，在各个 Run Configuration 的 Environment variables 中设置 `ROCKETMQ_NAMESRV_ADDR`。

| 入口类（包前缀 `com.huangch.rocketmq`） | 参数 | 默认行为 |
| --- | --- | --- |
| `BatchMessageProducerDemo` | 无 | 向 `StudyBatchTopic` 批量发送 32 条普通消息 |
| `BatchMessageConsumerDemo` | `[Topic] [消费组] [拉取批量大小]` | 消费 `StudyBatchTopic`，组名 `study-batch-consumer`，批量大小 `16` |
| `TransactionMessageProducerDemo` | `[COMMIT / ROLLBACK / CHECK_COMMIT / CHECK_ROLLBACK]` | 依次发送四种事务场景，保持进程在线等待 Broker 回查 |
| `DelayMessageProducerDemo` | `[延迟等级]` | 向 `StudyDelayTopic` 发送等级 `3` 的延迟消息 |

#### 批量读取

1. 运行 `BatchMessageProducerDemo` 发送消息。
2. 运行 `BatchMessageConsumerDemo`，或显式传入 `StudyBatchTopic study-batch-consumer 16`。
3. 观察每批条数、消息 Key、队列、队列偏移量、发送至读取的耗时和消息体；按 Ctrl+C 停止消费者。

消费者使用 `DefaultLitePullConsumer.poll()` 拉取一批消息，关闭自动提交。整批处理完成后，按 Topic、Broker 和队列提交本批最大偏移量的下一位，并请求持久化消费进度；业务处理抛异常则退出，不继续读取或提交后续批次。批量大小接受 `1..1024`，它是拉取参数，不保证每次返回指定条数，也不保证跨队列顺序。

新消费组从最早可用消息读取；已有组从已保存的进度继续。重新观察历史消息时使用新的消费组名。同一组的消费者应保持相同订阅；下面的事务、延迟示例使用各自的消费组。

提交消费进度与业务操作不是同一原子事务，提交失败、进程退出或重平衡可能导致重复读取。业务处理需按业务 Key 幂等；demo 不提供自动业务重试或死信处理，处理失败后修复原因，再重启消费者。

#### 事务消息

1. 启动 `BatchMessageConsumerDemo`，参数为 `StudyTransactionTopic study-transaction-consumer 16`。
2. 启动 `TransactionMessageProducerDemo`，无参数时演示全部场景，也可传入单个场景名。
3. 观察生产者的本地事务日志、Broker 回查日志和消费者的消息输出。

| 场景 | 本地模拟结果 | 首次返回 Broker | 消费者预期 |
| --- | --- | --- | --- |
| `COMMIT` | 成功 | `COMMIT_MESSAGE` | 可读取 |
| `ROLLBACK` | 失败 | `ROLLBACK_MESSAGE` | 不投递 |
| `CHECK_COMMIT` | 成功 | `UNKNOW` | 回查确认提交后可读取 |
| `CHECK_ROLLBACK` | 失败 | `UNKNOW` | 回查确认回滚后不投递 |

`UNKNOW` 是客户端枚举的实际名称。`DemoTransactionListener` 按消息业务 Key 保存并查询模拟事务结果；缺失的结果返回 `UNKNOW`。Broker 回查并非立即发生，具体时间由 Broker 配置和负载决定。生产者需保持在线，观察完成后按 Ctrl+C 退出。

本地事务结果仅保存在单进程内存，不执行真实订单或数据库事务，不支持进程重启恢复和多实例共享。真实业务需将业务操作与事务状态记录放在同一本地数据库事务中持久化，回查时读取该记录；不能仅依赖 `@Transactional` 将数据库与 RocketMQ 自动组成同一事务。

#### 延迟消息

1. 启动 `BatchMessageConsumerDemo`，参数为 `StudyDelayTopic study-delay-consumer 16`。
2. 启动 `DelayMessageProducerDemo`，默认等级 `3`；也可传入 `1`、`5` 等等级。
3. 观察消费者的 `elapsedMs`，表示消息发送到本次读取的耗时，包含投递、拉取与处理等待时间，不代表精确调度误差。

示例使用 `setDelayTimeLevel`，不是 gRPC 客户端的指定时间戳定时消息。接受等级 `1..18`，时长以 Broker 的 `messageDelayLevel` 配置为准。默认等级如下：

| 等级 | 1 | 2 | 3 | 4 | 5 | 6 | 7 | 8 | 9 |
| --- | --- | --- | --- | --- | --- | --- | --- | --- | --- |
| 延迟 | 1秒 | 5秒 | 10秒 | 30秒 | 1分 | 2分 | 3分 | 4分 | 5分 |

| 等级 | 10 | 11 | 12 | 13 | 14 | 15 | 16 | 17 | 18 |
| --- | --- | --- | --- | --- | --- | --- | --- | --- | --- |
| 延迟 | 6分 | 7分 | 8分 | 9分 | 10分 | 20分 | 30分 | 1小时 | 2小时 |

延迟消息不保证精确到点执行；订单超时等实际业务在消费时仍需检查最新业务状态，并做好幂等。

#### 无 Broker 单元测试

`RocketMqDemoTest` 使用 Mockito 验证空批次、整批成功后提交、业务失败不提交、多队列偏移量、事务状态与回查、延迟等级边界、发送结果校验；不启动 Spring，也不连接 Broker。

```shell
mvn -pl spring-lab -am "-Dtest=RocketMqDemoTest" "-Dsurefire.failIfNoSpecifiedTests=false" test
```

源码参考：[LitePull 客户端](https://github.com/apache/rocketmq/blob/rocketmq-all-5.5.1/client/src/main/java/org/apache/rocketmq/client/consumer/DefaultLitePullConsumer.java)、[事务消息示例](https://github.com/apache/rocketmq/tree/rocketmq-all-5.5.1/example/src/main/java/org/apache/rocketmq/example/transaction)、[Broker 延迟配置](https://github.com/apache/rocketmq/blob/rocketmq-all-5.5.1/store/src/main/java/org/apache/rocketmq/store/config/MessageStoreConfig.java)。

### cloud-gateway：网关与微服务联调

配置文件：`cloud-gateway/src/main/resources/bootstrap.yml`。

| 访问前缀 | 默认目标 | 转发规则 |
| --- | --- | --- |
| `/java-toolbox/**` | `http://localhost:8080` | 去掉 `/java-toolbox` 后转发 |
| `/spring-lab/**` | `http://localhost:8081` | 去掉 `/spring-lab` 后转发 |

`ModifyResponseCodeFilter` 是全局过滤器实验，将后端 HTTP `500` 状态改为 `400`。

网关默认使用本地直连，不注册到 Nacos。以下环境变量可覆盖路由与服务发现配置：

| 环境变量 | 默认值 | 用途 |
| --- | --- | --- |
| `JAVA_TOOLBOX_URI` | `http://localhost:8080` | `java-toolbox` 路由目标 |
| `SPRING_LAB_URI` | `http://localhost:8081` | `spring-lab` 路由目标 |
| `NACOS_DISCOVERY_ENABLED` | `false` | 网关 Nacos 服务发现开关 |

使用 Nacos 负载均衡时，启动注册中心，将网关的 `NACOS_DISCOVERY_ENABLED` 设为 `true`，并把目标 URI 配置为 `lb://服务名`，例如 `lb://java-toolbox` 或 `lb://spring-lab`。对应后端服务也必须引入服务发现依赖、启用注册，并配置匹配的 `spring.application.name`；`java-toolbox` 默认不引入服务发现依赖。

## 构建与运行

### 环境

- JDK 17，`JAVA_HOME` 和 Maven 使用同一个 JDK。
- Maven 3.8+。
- IDEA 导入根目录 `pom.xml`，修改模块依赖后重新加载 Maven 项目。
- 构建 `spring-lab` 需要其私有依赖；文档相关依赖使用父 POM 中配置的第三方 Maven 仓库。
- 本地缓存提示 `present, but unavailable` 时，检查 Maven `settings.xml` 中的仓库 ID 与缓存来源是否一致。

以下命令均在仓库根目录执行。

```shell
# 编译通用工具、Spring 工具、网关，不包含私有模块
mvn -pl java-toolbox,cloud-gateway -am -DskipTests compile

# 运行不依赖 Spring 的单元测试
mvn -pl java-toolbox -am "-Dtest=CollectionsTest,BaseToolsTest" "-Dsurefire.failIfNoSpecifiedTests=false" test

# 编译 Spring 与中间件实验服务
mvn -pl spring-lab -am -DskipTests compile

# 清理并编译三个服务，不包含 zyaud
mvn -pl java-toolbox,spring-lab,cloud-gateway -am -DskipTests clean compile

# 打包工具服务，不运行需要外部环境的实验测试
mvn -pl java-toolbox -am -DskipTests package
```

在 IDEA 中分别运行 `BootApplication`、`BaseApplication`、`GatewayApplication`。普通工具也可直接调用或通过单元测试验证，不需要启动 Spring。

联调顺序：准备实验所需的中间件与授权配置，启动两个后端服务，再启动网关。示例请求路径为 `POST http://localhost:8000/java-toolbox/demo`；需要 multipart 文件字段 `file`，对应后端示例方法当前没有业务处理。

## 代码存放约定

- 通用 Java 工具和可复用的 Spring / Web 工具放入 `java-toolbox`，按功能组织到 `utils` 下；纯 Java 工具不主动引入 Spring API。
- 依赖完整容器流程或外部中间件的实验放入 `spring-lab`，按实验主题分包，主题内再组织 `config`、`controller`、`service`、`model` 等代码。
- 网关路由、过滤器与网关配置放入 `cloud-gateway`。
- 演示模型、实验目标和示例入口放入 `examples`，与通用工具区分。
- 普通单元测试放入所属模块的 `src/test/java`；启动 Spring、访问数据库或远程服务的测试单独按需运行。
- `zyaud` 独立维护。
- `target`、各级 `logs` 和本地代码索引目录不纳入版本管理；本地已有文件可保留。
