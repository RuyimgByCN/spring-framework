# Spring Framework 5.3.39 已知安全漏洞清单

- **基线版本**：`Spring Framework 5.3.39`（5.3.x 最后一个开源维护版本；5.3.x 于 2024-08-31 停止开源支持，后续官方补丁均发布于商业 LTS 版本 `5.3.40+` 及开源 `6.x` / `7.x`）
- **统计截止日期**：`2026-12-08`
- **当前修复进度**：`56 / 56` 已修复
- **说明**：本清单涵盖经 `spring.io/security` 官方公告核实受 `5.3.39+` 影响的全部 **53 个 CVE**，外加 **3 个**官方公告仅列 `6.x`/`7.x` 但 `5.3.39` 同源受影响的主动回移修复（`CVE-2025-41234`、`CVE-2026-41854`、`CVE-2026-59418`），合计 **56 个 CVE**；仅存在于 `6.x`/`7.x` 新增特性中的漏洞已单独排除在文末对照表中。

---

## 总览统计

| 严重级别 | 数量 | 已修复 |
| --- | ---: | ---: |
| Critical（严重） | 2 | 2 |
| High（高危） | 11 | 11 |
| Medium（中危） | 36 | 36 |
| Low（低危） | 7 | 7 |
| **合计** | **56** | **56** |

---

## 一、Critical（严重，2 项）

- [x] **CVE-2026-47884** — `XsltView` 路径限制不当导致 SSRF / RCE（CWE-22）
  - **级别 / 商业修复版本**：Critical / 5.3.49+（或更高 LTS）
  - **受影响模块与核心代码**：`spring-webmvc`（`spring-webmvc/src/main/java/org/springframework/web/servlet/view/xslt/XsltView.java`）
  - **漏洞描述与触发条件**：Spring MVC 使用 `XsltView` 且存在通配映射（如 `/**`）允许在未显式指定视图名的情况下渲染视图时，攻击者可通过构造请求路径加载非预期 XSLT 样式表，触发 SSRF 甚至 RCE。
  - **修复要点**：限制通过 `RequestToViewNameTranslator` 隐式解析视图名时的路径规范化与目录穿越校验，拒绝越界资源加载并加固 XSLT 加载解析器。
  - **参考公告**：https://spring.io/security/cve-2026-47884

- [x] **CVE-2026-47892** — WebFlux 函数式端点运行于 `DispatcherServlet` 时 Header Predicate 绕过
  - **级别 / 商业修复版本**：Critical / 5.3.50+
  - **受影响模块与核心代码**：`spring-webflux`、`spring-webmvc`（`spring-webflux/src/main/java/org/springframework/web/reactive/function/server/RouterFunctions.java`、`spring-webmvc/src/main/java/org/springframework/web/servlet/function/RouterFunctions.java`）
  - **漏洞描述与触发条件**：WebFlux 函数式端点（`RouterFunction`）部署在 Servlet 栈 `DispatcherServlet` 上时，针对 HTTP `OPTIONS` 预检请求处理不一致，攻击者可构造请求绕过基于 Header 的路由断言（Header Predicate），进而绕过鉴权/路由保护规则。
  - **修复要点**：对齐预检请求下 Header Predicate 的匹配逻辑，确保不会在 `OPTIONS` 预检路径中错误匹配或跳过 Header 条件检查。
  - **参考公告**：https://spring.io/security/cve-2026-47892

---

## 二、High（高危，11 项）

- [x] **CVE-2024-38816** — `WebMvc.fn` / `WebFlux.fn` 静态资源路径穿越
  - **级别 / 商业修复版本**：High / 5.3.40
  - **受影响模块与核心代码**：`spring-webmvc`、`spring-webflux`（`spring-webmvc/src/main/java/org/springframework/web/servlet/function/RouterFunctions.java`、`spring-webflux/src/main/java/org/springframework/web/reactive/function/server/RouterFunctions.java`）
  - **漏洞描述与触发条件**：使用 `RouterFunctions.resources(...)` 配合 `FileSystemResource` 提供静态资源时，恶意 URL 路径可绕过校验读取静态资源根目录之外的任意文件。
  - **修复要点**：在函数式静态资源路由处理中加强路径规范化、解码后校验与非法字符/穿越序列拦截。
  - **参考公告**：https://spring.io/security/cve-2024-38816

- [x] **CVE-2024-38819** — `WebMvc.fn` / `WebFlux.fn` 静态资源路径穿越（二次绕过）
  - **级别 / 商业修复版本**：High / 5.3.41
  - **受影响模块与核心代码**：`spring-webmvc`、`spring-webflux`（`RouterFunctions.java`、`spring-webmvc/src/main/java/org/springframework/web/servlet/resource/PathResourceResolver.java`、`spring-webflux/src/main/java/org/springframework/web/reactive/resource/PathResourceResolver.java`）
  - **漏洞描述与触发条件**：针对 `CVE-2024-38816` 的补充绕过，当应用通过函数式 Web 框架配合 `FileSystemResource` 暴露静态文件时，特定 URL 编码或路径构造仍可突破资源目录边界。
  - **修复要点**：统一收敛并校验解析后的真实相对路径，确保 `Resource.createRelative` 结果严格位于基准位置之内。
  - **参考公告**：https://spring.io/security/cve-2024-38819

- [x] **CVE-2025-41242** — 非标准 Servlet 容器下 Spring MVC 静态资源路径穿越
  - **级别 / 商业修复版本**：High / 5.3.44
  - **受影响模块与核心代码**：`spring-webmvc`（`spring-webmvc/src/main/java/org/springframework/web/servlet/resource/ResourceHttpRequestHandler.java`、`spring-webmvc/src/main/java/org/springframework/web/servlet/resource/PathResourceResolver.java`）
  - **漏洞描述与触发条件**：在未严格遵守 Servlet 规范处理路径的容器中部署 Spring MVC 静态资源服务时，攻击者可通过特制路径绕过检查并产生路径穿越。
  - **修复要点**：在 `ResourceHttpRequestHandler` / `PathResourceResolver` 层面独立执行严格路径净化，不依赖外部容器的路径规范化保证。
  - **参考公告**：https://spring.io/security/cve-2025-41242

- [x] **CVE-2025-41249** — 泛型父类型方法注解检测缺陷导致方法级鉴权绕过
  - **级别 / 商业修复版本**：High / 5.3.45
  - **受影响模块与核心代码**：`spring-core`（`spring-core/src/main/java/org/springframework/core/annotation/TypeMappedAnnotations.java`）
  - **漏洞描述与触发条件**：当目标类继承了带无界泛型的参数化父类型并在方法上使用注解（如结合 Spring Security `@EnableMethodSecurity` 的 `@PreAuthorize` 等）时，注解检测可能无法正确解析方法注解，导致鉴权被静默绕过。
  - **修复要点**：修复 `spring-core` 注解扫描与桥接方法/泛型层级解析逻辑，确保无界泛型父类型下的声明方法注解可被正确合并识别。
  - **参考公告**：https://spring.io/security/cve-2025-41249

- [x] **CVE-2026-41842** — 版本化静态资源解析 DoS
  - **级别 / 商业修复版本**：High / 5.3.49
  - **受影响模块与核心代码**：`spring-webmvc`、`spring-webflux`（`spring-webmvc/src/main/java/org/springframework/web/servlet/resource/VersionResourceResolver.java`、`spring-webflux/src/main/java/org/springframework/web/reactive/resource/VersionResourceResolver.java`）
  - **漏洞描述与触发条件**：启用基于文件系统的版本化静态资源解析时，攻击者发送特定慢速或恶意构造的请求，导致 HTTP 连接和工作线程被长期占用，引发拒绝服务。
  - **修复要点**：对版本化资源解析路径增加前置合法性过滤与资源匹配限制，避免昂贵且无效的文件系统/流读取操作。
  - **参考公告**：https://spring.io/security/cve-2026-41842

- [x] **CVE-2026-41843** — 版本化静态资源路径穿越
  - **级别 / 商业修复版本**：High / 5.3.49
  - **受影响模块与核心代码**：`spring-webmvc`、`spring-webflux`（`VersionResourceResolver.java`、`PathResourceResolver.java`）
  - **漏洞描述与触发条件**：在启用版本化静态资源支持且从文件系统提供资源时，如果攻击者可获取或猜测资源元数据，可利用版本策略解析过程中的路径拼接进行路径穿越。
  - **修复要点**：在 `VersionResourceResolver` 移除/还原版本片段后再次进行严格的路径穿越校验。
  - **参考公告**：https://spring.io/security/cve-2026-41843

- [x] **CVE-2026-41849** — SpEL 表达式整数溢出导致 DoS
  - **级别 / 商业修复版本**：High / 5.3.49
  - **受影响模块与核心代码**：`spring-expression`
  - **漏洞描述与触发条件**：解析或求值外部可控的 SpEL 表达式时，特定表达式可触发整数溢出，导致异常循环、超大内存分配或过度 CPU 消耗。
  - **修复要点**：在 SpEL 算术运算、索引/重复/集合切片与容量计算处增加溢出检查与上限约束。
  - **参考公告**：https://spring.io/security/cve-2026-41849

- [x] **CVE-2026-41850** — SpEL 表达式算法复杂度 DoS
  - **级别 / 商业修复版本**：High / 5.3.49
  - **受影响模块与核心代码**：`spring-expression`
  - **漏洞描述与触发条件**：应用对不可信输入执行 SpEL 表达式求值时，恶意构造的嵌套/重复求值表达式可引发非线性时间或空间复杂度膨胀，耗尽 CPU 与内存。
  - **修复要点**：对 SpEL 表达式求值深度、正则/操作符复杂度及中间结果规模加入防护上限。
  - **参考公告**：https://spring.io/security/cve-2026-41850

- [x] **CVE-2026-41855** — JMS Jackson 消息转换器不安全反序列化
  - **级别 / 商业修复版本**：High / 5.3.49
  - **受影响模块与核心代码**：`spring-jms`（`spring-jms/src/main/java/org/springframework/jms/support/converter/MappingJackson2MessageConverter.java`）
  - **漏洞描述与触发条件**：在不可信的 JMS 消息环境中，`MappingJackson2MessageConverter` 基于消息头中的类型信息加载目标类时缺少严格的类型白名单/受限解析机制，可能触发任意类实例化与 Gadget 链反序列化风险。
  - **修复要点**：为 JMS 消息头类型映射引入安全默认校验或可信类解析限制，防止从不可信消息反序列化任意类。
  - **参考公告**：https://spring.io/security/cve-2026-41855

- [x] **CVE-2026-47893** — WebFlux `HandshakeWebSocketService` 异常原因泄露请求头
  - **级别 / 商业修复版本**：High / 5.3.50+
  - **受影响模块与核心代码**：`spring-webflux`（`spring-webflux/src/main/java/org/springframework/web/reactive/socket/server/support/HandshakeWebSocketService.java`）
  - **漏洞描述与触发条件**：WebFlux WebSocket 握手校验 `Upgrade` 或 `Connection` 请求头失败时，异常原因（及 Debug 日志）直接拼接了完整 `HttpHeaders`，可能向客户端或日志暴露 `Authorization`、`Cookie` 等敏感请求头。
  - **修复要点**：将非法 `Upgrade` / `Connection` 握手错误响应改用静态提示文案（`Can "Upgrade" only to "WebSocket".` 与 `"Connection" must be "upgrade".`），不再回显请求头内容。
  - **参考公告**：https://spring.io/security/cve-2026-47893

- [x] **CVE-2026-59374** — `DataBinder` 索引/嵌套数据类型绕过 `allowedFields` / `disallowedFields`
  - **级别 / 商业修复版本**：High / 5.3.50+
  - **受影响模块与核心代码**：`spring-context`、`spring-beans`（`spring-context/src/main/java/org/springframework/validation/DataBinder.java`、`spring-beans/src/main/java/org/springframework/beans/PropertyAccessorUtils.java`）
  - **漏洞描述与触发条件**：使用 `DataBinder` 的 `allowedFields` / `disallowedFields` 限制参数绑定时，攻击者可利用索引（数组/List）或嵌套 Map 语法构造属性路径绕过字段过滤规则，篡改被禁止绑定的属性。
  - **修复要点**：增强属性路径规范化（canonicalization）及对带索引/键语法的精确匹配，防止通过特殊下标或嵌套形式逃逸规则校验。
  - **参考公告**：https://spring.io/security/cve-2026-59374

---

## 三、Medium（中危，36 项）

- [x] **CVE-2024-38820** — `DataBinder` `disallowedFields` 大小写/区域敏感匹配绕过
  - **级别 / 商业修复版本**：Medium / 5.3.41（5.3.43 补充）
  - **受影响模块与核心代码**：`spring-context`（`spring-context/src/main/java/org/springframework/validation/DataBinder.java`）
  - **漏洞描述与触发条件**：`DataBinder` 对 `disallowedFields` 做大小写转换匹配时受默认 `Locale`（如土耳其语 `i`/`İ`）影响，可能导致特定字符组合绕过字段黑名单。
  - **修复要点**：使用 `Locale.ROOT` 或区域无关的小写/大小写不敏感比较逻辑。
  - **参考公告**：https://spring.io/security/cve-2024-38820

- [x] **CVE-2024-38828** — Spring MVC `@RequestBody byte[]` 参数 DoS
  - **级别 / 商业修复版本**：Medium / 5.3.42
  - **受影响模块与核心代码**：`spring-web`（`spring-web/src/main/java/org/springframework/http/converter/ByteArrayHttpMessageConverter.java`）
  - **漏洞描述与触发条件**：Spring MVC 控制器方法接收 `@RequestBody byte[]` 参数时，缺少对未声明合理长度或恶意超大请求体读取内存的限制，易被大请求耗尽内存引发 DoS。
  - **修复要点**：为 `ByteArrayHttpMessageConverter` 的读取缓冲与最大字节数增加限制支持与防溢出保护。
  - **参考公告**：https://spring.io/security/cve-2024-38828

- [x] **CVE-2025-22233** — `DataBinder` `disallowedFields` 大小写匹配二次绕过
  - **级别 / 商业修复版本**：Medium / 5.3.43
  - **受影响模块与核心代码**：`spring-context`（`spring-context/src/main/java/org/springframework/validation/DataBinder.java`）
  - **漏洞描述与触发条件**：在 `CVE-2024-38820` 修复之后，部分请求参数名称大小写及模式匹配边界情况仍可绕过 `disallowedFields` 检查。
  - **修复要点**：统一 `DataBinder` 中字段模式匹配与输入字段名的标准化比较规则。
  - **参考公告**：https://spring.io/security/cve-2025-22233

- [x] **CVE-2025-41234** — 非 ASCII 字符集 `Content-Disposition` 反射文件下载（RFD）攻击
  - **级别 / 商业修复版本**：Medium / 5.3.44+
  - **受影响模块与核心代码**：`spring-web`（`spring-web/src/main/java/org/springframework/http/ContentDisposition.java`）
  - **漏洞描述与触发条件**：应用使用来源于不可信用户输入的 `filename` 构建带非 ASCII 字符集的 `Content-Disposition` 响应头时，未充分清理的控制或编码字符可触发反射文件下载（RFD）攻击。
  - **修复要点**：对 `ContentDisposition` 文件名编码与头输出进行严格转义/过滤。
  - **参考公告**：https://spring.io/security/cve-2025-41234

- [x] **CVE-2025-41254** — STOMP over WebSocket CSRF / 安全绕过
  - **级别 / 商业修复版本**：Medium / 5.3.45+
  - **受影响模块与核心代码**：`spring-messaging`、`spring-websocket`（`spring-messaging/src/main/java/org/springframework/messaging/simp/broker/SimpleBrokerMessageHandler.java`）
  - **漏洞描述与触发条件**：STOMP over WebSocket 应用中，攻击者可通过特定消息/连接流程绕过安全与 CSRF 防护向受保护目的地发送未经授权的 STOMP 消息。
  - **修复要点**：核查 STOMP 消息头、保留头与安全校验边界，防止伪造内部或受限帧绕过拦截器。
  - **参考公告**：https://spring.io/security/cve-2025-41254

- [x] **CVE-2026-22737** — `ScriptTemplateView` 路径限制不当导致内容泄露
  - **级别 / 商业修复版本**：Medium / 5.3.47
  - **受影响模块与核心代码**：`spring-webmvc`、`spring-webflux`（`spring-webmvc/src/main/java/org/springframework/web/servlet/view/script/ScriptTemplateView.java`、`spring-webflux/src/main/java/org/springframework/web/reactive/result/view/script/ScriptTemplateView.java`）
  - **漏洞描述与触发条件**：使用 Java 脚本引擎模板视图（如 JRuby/Jython）且存在 `/**` 映射到未显式指定视图名的渲染路径时，攻击者可读取脚本模板目录之外的文件内容。
  - **修复要点**：在解析视图模板资源路径时强制进行路径规范化与根目录边界校验。
  - **参考公告**：https://spring.io/security/cve-2026-22737

- [x] **CVE-2026-22740** — WebFlux Multipart 临时文件未清理导致磁盘耗尽 DoS
  - **级别 / 商业修复版本**：Medium / 5.3.48
  - **受影响模块与核心代码**：`spring-web`（`spring-web/src/main/java/org/springframework/http/codec/multipart/DefaultPartHttpMessageReader.java`、`spring-web/src/main/java/org/springframework/http/codec/multipart/SynchronossPartHttpMessageReader.java`）
  - **漏洞描述与触发条件**：WebFlux 处理大于 10KB 的 Multipart 分片时会写入临时文件；当客户端提前断开或响应式流水线发生异常/取消时，临时文件可能遗留未删除，持续攻击会耗尽磁盘空间。
  - **修复要点**：确保在所有终止信号（`onError`、`onCancel`、异常中断）路径上可靠释放并删除 Multipart 临时文件。
  - **参考公告**：https://spring.io/security/cve-2026-22740

- [x] **CVE-2026-22745** — Windows 平台静态资源慢解析 DoS
  - **级别 / 商业修复版本**：Medium / 5.3.48+
  - **受影响模块与核心代码**：`spring-webmvc`、`spring-webflux`（`PathResourceResolver.java`）
  - **漏洞描述与触发条件**：在 Windows 平台上从文件系统提供静态资源时，未认证攻击者可发送特制路径触发高开销的文件系统检查（如 `File.canRead()` / UNC 或特殊设备路径检查），阻塞工作线程或连接造成 DoS。
  - **修复要点**：在访问本地文件系统检查前拦截 Windows 非法设备名、UNC 路径及异常路径模式。
  - **参考公告**：https://spring.io/security/cve-2026-22745

- [x] **CVE-2026-41838** — WebSocket Session ID 可预测
  - **级别 / 商业修复版本**：Medium / 5.3.49 / 5.3.52
  - **受影响模块与核心代码**：`spring-websocket`（`spring-websocket/src/main/java/org/springframework/web/socket/server/support/DefaultHandshakeHandler.java`）
  - **漏洞描述与触发条件**：`spring-websocket` 生成 WebSocket Session ID 时未使用密码学安全的随机数生成器（或熵不足），在授权规则较弱的场景下存在会话劫持风险。
  - **修复要点**：使用密码学安全的 `IdGenerator` / `SecureRandom` 生成不可预测的 WebSocket Session ID。
  - **参考公告**：https://spring.io/security/cve-2026-41838

- [x] **CVE-2026-41839** — WebFlux 会话固定（Session Fixation）提权
  - **级别 / 商业修复版本**：Medium / 5.3.49 / 5.3.52
  - **受影响模块与核心代码**：`spring-web`（`spring-web/src/main/java/org/springframework/web/server/session/DefaultWebSessionManager.java`）
  - **漏洞描述与触发条件**：当 WebFlux 应用存在受损子域（如 XSS）时，攻击者可通过会话固定/竞态流程将已知的 Session ID 替换为已认证用户的有效会话。
  - **修复要点**：加固 `WebSession` 创建、ID 变更（`changeSessionId`）及并发持久化逻辑，消除会话固定竞态窗口。
  - **参考公告**：https://spring.io/security/cve-2026-41839

- [x] **CVE-2026-41840** — WebFlux 恶意 Multipart 请求内存耗尽 DoS
  - **级别 / 商业修复版本**：Medium / 5.3.49 / 5.3.52
  - **受影响模块与核心代码**：`spring-web`（`DefaultPartHttpMessageReader.java`、`SynchronossPartHttpMessageReader.java`）
  - **漏洞描述与触发条件**：WebFlux 解析恶意构造的 Multipart 请求时（如大量空分片、头部或边界异常分片），可能绕过内存限制导致堆内存耗尽。
  - **修复要点**：严格计入所有分片元数据与缓冲占用至 `maxInMemorySize` 及分片数量上限。
  - **参考公告**：https://spring.io/security/cve-2026-41840

- [x] **CVE-2026-41841** — 静态资源缓存共享导致受保护资源信息泄露
  - **级别 / 商业修复版本**：Medium / 5.3.49
  - **受影响模块与核心代码**：`spring-webmvc`、`spring-webflux`（`spring-webmvc/src/main/java/org/springframework/web/servlet/resource/CachingResourceResolver.java`、`spring-webflux/src/main/java/org/springframework/web/reactive/resource/CachingResourceResolver.java`）
  - **漏洞描述与触发条件**：当配置了多个静态资源处理器且共享缓存并存在鉴权差异时，若公开资源与受保护资源同名，缓存命中可能将受保护资源内容返回给未授权用户。
  - **修复要点**：在缓存键中隔离资源处理器/基准路径上下文，防止跨处理器共享同一缓存条目。
  - **参考公告**：https://spring.io/security/cve-2026-41841

- [x] **CVE-2026-41844** — `/**` 无显式视图名映射下 `redirect:` 开放重定向
  - **级别 / 商业修复版本**：Medium / 5.3.49
  - **受影响模块与核心代码**：`spring-webmvc`、`spring-webflux`（`RequestToViewNameTranslator` / `UrlBasedViewResolver` 相关链路）
  - **漏洞描述与触发条件**：当配置了 `/**` 通配路由且未显式指定视图名时，攻击者可构造包含 `redirect:` 前缀的请求路径，诱导视图解析器返回 302 跳转到外部恶意站点。
  - **修复要点**：禁止或转义由隐式请求路径推导出的视图名中的 `redirect:` / `forward:` 特殊前缀。
  - **参考公告**：https://spring.io/security/cve-2026-41844

- [x] **CVE-2026-41845** — `JavaScriptUtils.javaScriptEscape()` 转义缺陷导致 XSS
  - **级别 / 商业修复版本**：Medium / 5.3.49
  - **受影响模块与核心代码**：`spring-web`（`spring-web/src/main/java/org/springframework/web/util/JavaScriptUtils.java`）
  - **漏洞描述与触发条件**：`JavaScriptUtils.javaScriptEscape()` 对部分特殊字符序列或上下文转义不完整，导致前端注入 JavaScript 代码并触发 XSS。
  - **修复要点**：补齐 `JavaScriptUtils.javaScriptEscape()` 对危险字符及 Unicode 行分隔/闭合标签序列的转义规则。
  - **参考公告**：https://spring.io/security/cve-2026-41845

- [x] **CVE-2026-41846** — JSP `<form:*>` 标签 `cssClass`/`cssErrorClass`/`cssStyle` 属性 XSS
  - **级别 / 商业修复版本**：Medium / 5.3.49
  - **受影响模块与核心代码**：`spring-webmvc`（`spring-webmvc/src/main/java/org/springframework/web/servlet/tags/form/AbstractHtmlElementTag.java`）
  - **漏洞描述与触发条件**：将用户输入直接传入 JSP `<form:*>` 标签的 `cssClass`、`cssErrorClass` 或 `cssStyle` 属性时，未进行 HTML 属性转义，可引发反射型 XSS。
  - **修复要点**：在渲染这些 CSS/样式属性时执行标准 HTML 转义。
  - **参考公告**：https://spring.io/security/cve-2026-41846

- [x] **CVE-2026-41847** — WebFlux Kotlin Router DSL 丢弃过滤器对 `ServerRequest` 的包装
  - **级别 / 商业修复版本**：Medium / 5.3.49
  - **受影响模块与核心代码**：`spring-webflux`（`spring-webflux/src/main/kotlin/org/springframework/web/reactive/function/server/RouterFunctionDsl.kt`、`spring-webflux/src/main/kotlin/org/springframework/web/reactive/function/server/CoRouterFunctionDsl.kt`）
  - **漏洞描述与触发条件**：在使用 WebFlux Kotlin Router DSL 并配合过滤器通过 `ServerRequestWrapper` 修改或增强请求时，DSL 内部可能错误地沿用原始请求而非过滤后传入的新 `ServerRequest`，使安全上下文增强被绕过。
  - **修复要点**：确保 Kotlin Router DSL 与协程路由包装层正确传递过滤器链传入的 `ServerRequest` 实例。
  - **参考公告**：https://spring.io/security/cve-2026-41847

- [x] **CVE-2026-41851** — SpEL 无界缓存增长导致内存耗尽 DoS
  - **级别 / 商业修复版本**：Medium / 5.3.49
  - **受影响模块与核心代码**：`spring-expression`
  - **漏洞描述与触发条件**：高频求值大量动态变化的 SpEL 表达式（例如内置正则缓存或反射/编译器元数据缓存）时，缓存缺乏容量上限与淘汰策略，最终导致内存耗尽。
  - **修复要点**：将无界缓存替换为有界缓存（LRU/固定上限）。
  - **参考公告**：https://spring.io/security/cve-2026-41851

- [x] **CVE-2026-41853** — Spring MVC 与 WebFlux Multipart 请求走私
  - **级别 / 商业修复版本**：Medium / 5.3.49 / 5.3.53
  - **受影响模块与核心代码**：`spring-web`
  - **漏洞描述与触发条件**：应用部署在 WAF 或反向代理之后并接收 Multipart 请求时，边界或分片头解析差异可能被用于 Multipart 请求走私，绕过前端代理的内容检查。
  - **修复要点**：严格遵循 RFC 规范校验 Multipart `boundary` 与各分片头部格式，拒绝畸形多值或歧义分隔符。
  - **参考公告**：https://spring.io/security/cve-2026-41853

- [x] **CVE-2026-41854** — `UriComponentsBuilder` 主机名解析缺陷导致 SSRF
  - **级别 / 商业修复版本**：Medium / 5.3.49
  - **受影响模块与核心代码**：`spring-web`（`spring-web/src/main/java/org/springframework/web/util/UriComponentsBuilder.java`）
  - **漏洞描述与触发条件**：应用使用 `UriComponentsBuilder` 解析并校验外部 URL 时，其对畸形主机名或 `@` / 反斜杠等特殊结构的解析结果与下游 HTTP 客户端不一致，导致主机白名单校验被绕过并引发 SSRF。
  - **修复要点**：对齐 RFC 3986 URI 解析规则，拒绝含歧义主机/userinfo 结构的非法 URL。
  - **参考公告**：https://spring.io/security/cve-2026-41854

- [x] **CVE-2026-47886** — SpEL `BigDecimal`/`BigInteger` 幂运算（`^`）无界指数 DoS
  - **级别 / 商业修复版本**：Medium / 5.3.49+
  - **受影响模块与核心代码**：`spring-expression`（`spring-expression/src/main/java/org/springframework/expression/spel/ast/OperatorPower.java`）
  - **漏洞描述与触发条件**：求值用户可控的 SpEL 表达式时，对 `BigDecimal` 或 `BigInteger` 操作数使用幂运算符 `^` 并传入极大指数，会触发海量运算耗尽 CPU 与堆内存。
  - **修复要点**：在 `OperatorPower` 中对 `BigDecimal`/`BigInteger` 幂运算指数与结果位数设定安全上限。
  - **参考公告**：https://spring.io/security/cve-2026-47886

- [x] **CVE-2026-47887** — `UrlFilenameViewController` 开放重定向
  - **级别 / 商业修复版本**：Medium / 5.3.49+
  - **受影响模块与核心代码**：`spring-webmvc`（`spring-webmvc/src/main/java/org/springframework/web/servlet/mvc/UrlFilenameViewController.java`）
  - **漏洞描述与触发条件**：Spring MVC 中将 `UrlFilenameViewController` 映射到末端通配路径（如 `/**`）且未配置视图前缀（prefix）时，攻击者可通过构造 URL 路径诱导开放重定向。
  - **修复要点**：对 `UrlFilenameViewController` 提取出的视图名校验危险前缀或路径结构，防止生成外部重定向目标。
  - **参考公告**：https://spring.io/security/cve-2026-47887

- [x] **CVE-2026-47888** — `RSocketMessageHandler` 畸形 `SETUP` 帧内存泄漏 DoS
  - **级别 / 商业修复版本**：Medium / 5.3.49+
  - **受影响模块与核心代码**：`spring-messaging`（`spring-messaging/src/main/java/org/springframework/messaging/rsocket/annotation/support/RSocketMessageHandler.java`）
  - **漏洞描述与触发条件**：攻击者反复发起 RSocket 连接并发送包含无效元数据的畸形 `SETUP` 帧时，服务端错误处理路径未释放或泄漏资源/内存，最终导致 OOM。
  - **修复要点**：修复 `RSocketMessageHandler` 中连接建立失败路径的资源/缓冲释放与状态清理。
  - **参考公告**：https://spring.io/security/cve-2026-47888

- [x] **CVE-2026-47891** — WebFlux `Jaxb2XmlDecoder` 配合 Aalto XML 绕过 `maxInMemorySize` 限制
  - **级别 / 商业修复版本**：Medium / 5.3.50 / 5.3.51
  - **受影响模块与核心代码**：`spring-web`（`spring-web/src/main/java/org/springframework/http/codec/xml/Jaxb2XmlDecoder.java`）
  - **漏洞描述与触发条件**：WebFlux 使用 `Jaxb2XmlDecoder` 配合 Aalto XML 解析器处理 XML 时，特制输入可使实际缓冲大小绕过 `maxInMemorySize` 限制导致内存耗尽。
  - **修复要点**：在 XML 事件/令牌切分流中严格累积原始字节或事件大小并强制执行 `maxInMemorySize`。
  - **参考公告**：https://spring.io/security/cve-2026-47891

- [x] **CVE-2026-59281** — `EscapedErrors` 无参 `getFieldError()` / `getFieldErrors()` 导致 XSS
  - **级别 / 商业修复版本**：Medium / 5.3.50+
  - **受影响模块与核心代码**：`spring-web`（`spring-web/src/main/java/org/springframework/web/bind/EscapedErrors.java`）
  - **漏洞描述与触发条件**：使用启用了 HTML 转义的 `EscapedErrors` 时，无参方法 `getFieldError()` 和 `getFieldErrors()` 未对返回的 `FieldError` 执行 HTML 转义包装，导致页面渲染时发生 XSS。
  - **修复要点**：补全无参 `getFieldError()` 和 `getFieldErrors()` 的转义包装逻辑。
  - **参考公告**：https://spring.io/security/cve-2026-59281

- [x] **CVE-2026-59282** — `DataBinder` 自增长集合无界索引分配 DoS
  - **级别 / 商业修复版本**：Medium / 5.3.50
  - **受影响模块与核心代码**：`spring-context`、`spring-beans`（`spring-context/src/main/java/org/springframework/validation/DataBinder.java`）
  - **漏洞描述与触发条件**：通过数据绑定向可自动增长的集合/列表绑定嵌套属性路径时，攻击者传入超大集合下标可触发无界内存分配与 DoS（绕过或补充既有限制）。
  - **修复要点**：在嵌套集合与各层级绑定过程中严格校 `autoGrowCollectionLimit`。
  - **参考公告**：https://spring.io/security/cve-2026-59282

- [x] **CVE-2026-59283** — SpEL 编译器模式（`IMMEDIATE` / `MIXED`）下 `SimpleEvaluationContext` 安全限制绕过与类加载泄漏
  - **级别 / 商业修复版本**：Medium / 5.3.50
  - **受影响模块与核心代码**：`spring-expression`（`spring-expression/src/main/java/org/springframework/expression/spel/standard/SpelCompiler.java`）
  - **漏洞描述与触发条件**：当 SpEL 编译器模式设为 `IMMEDIATE` 或 `MIXED` 时，通过 `SimpleEvaluationContext` 求值可能绕过既定安全防护限制，并导致动态编译类加载器持续增长引发 Metaspace/内存泄漏。
  - **修复要点**：限制 `SimpleEvaluationContext` 与编译器生成字节码的交互边界，并约束已编译表达式类生成与回收策略。
  - **参考公告**：https://spring.io/security/cve-2026-59283

- [x] **CVE-2026-59389** — WebFlux Multipart Part 走私
  - **级别 / 商业修复版本**：Medium / 5.3.50+
  - **受影响模块与核心代码**：`spring-web`（`spring-web/src/main/java/org/springframework/http/codec/multipart/DefaultPartHttpMessageReader.java`）
  - **漏洞描述与触发条件**：WebFlux 解析 Multipart 请求并向后端/下游转发分片数据时，特制 Multipart 载荷可造成分片边界解析歧义，进而绕过应用层检查（Part Smuggling）。
  - **修复要点**：进一步严格化 Multipart 分片头与边界解析状态机。
  - **参考公告**：https://spring.io/security/cve-2026-59389

- [x] **CVE-2026-59390** — 直接配置 `WebSocketHttpRequestHandler` 缺少默认 `Origin` 校验（CSWSH）
  - **级别 / 商业修复版本**：Medium / 5.3.50 / 5.3.51
  - **受影响模块与核心代码**：`spring-websocket`（`spring-websocket/src/main/java/org/springframework/web/socket/server/support/WebSocketHttpRequestHandler.java`）
  - **漏洞描述与触发条件**：当应用直接实例化并配置 `WebSocketHttpRequestHandler`（而非通过 `WebSocketHandlerRegistry`）时，默认未配置同源校验拦截器，导致易受跨站 WebSocket 劫持（CSWSH）攻击。
  - **修复要点**：在 `WebSocketHttpRequestHandler` 默认握手拦截器链中启用合理的默认 `OriginHandshakeInterceptor`（同源策略）。
  - **参考公告**：https://spring.io/security/cve-2026-59390

- [x] **CVE-2026-59391** — STOMP Broker Relay 消息走私与目标授权绕过
  - **级别 / 商业修复版本**：Medium / 5.3.50+
  - **受影响模块与核心代码**：`spring-messaging`（`spring-messaging/src/main/java/org/springframework/messaging/simp/stomp/StompBrokerRelayMessageHandler.java`）
  - **漏洞描述与触发条件**：使用外部 STOMP Broker 并通过 Spring `StompBrokerRelayMessageHandler` 转发时，已认证用户可发送特定序列的 STOMP 帧走私消息，绕过目标地址（destination）授权检查。
  - **修复要点**：在 STOMP 解码与中继转发环节严格校验帧头/帧体边界和禁止保留或注入分隔符。
  - **参考公告**：https://spring.io/security/cve-2026-59391

- [x] **CVE-2026-59392** — STOMP over SockJS 用户定向消息泄露
  - **级别 / 商业修复版本**：Medium / 5.3.50+
  - **受影响模块与核心代码**：`spring-messaging`、`spring-websocket`（`UserDestinationMessageHandler` / SockJS 会话路由）
  - **漏洞描述与触发条件**：使用 STOMP over SockJS 且通过 `SimpMessagingTemplate.convertAndSendToUser` 向特定用户推送消息时，已认证攻击者可通过操纵 SockJS 会话接收本应发送给其他活跃用户的消息。
  - **修复要点**：校验 SockJS 会话标识与目标用户归属，防止跨用户会话绑定或订阅盗取。
  - **参考公告**：https://spring.io/security/cve-2026-59392

- [x] **CVE-2026-59393** — `Jaxb2XmlDecoder` 配合 Aalto XML 绕过 `maxInMemorySize` 后续修复
  - **级别 / 商业修复版本**：Medium / 5.3.51+
  - **受影响模块与核心代码**：`spring-web`（`spring-web/src/main/java/org/springframework/http/codec/xml/Jaxb2XmlDecoder.java`）
  - **漏洞描述与触发条件**：`CVE-2026-47891` 的后续绕过场景，特定构造的 XML 载荷仍可在 Aalto XML 解析器下突破 `maxInMemorySize` 限制导致内存过量消耗。
  - **修复要点**：完善 `Jaxb2XmlDecoder` 对输入分块/事件缓冲的内存统计边界，覆盖全部 Aalto XML 异步解析分支。
  - **参考公告**：https://spring.io/security/cve-2026-59393

- [x] **CVE-2026-59280** — FreeMarker `SpringTemplateLoader` 反斜杠路径穿越
  - **级别 / 商业修复版本**：Medium / 5.3.50+
  - **受影响模块与核心代码**：`spring-context-support`（`spring-context-support/src/main/java/org/springframework/ui/freemarker/SpringTemplateLoader.java`）
  - **漏洞描述与触发条件**：使用 FreeMarker 配合 `SpringTemplateLoader` 且模板名受用户输入影响时，含反斜杠（`\`）的模板名可能绕过路径限制读取模板目录外资源。
  - **修复要点**：在 `SpringTemplateLoader.findTemplateSource` 中拒绝包含反斜杠 `\` 的模板名并直接返回 `null`。
  - **参考公告**：https://spring.io/security/cve-2026-59280

- [x] **CVE-2026-59398** — 基于请求参数的内容协商无界缓存导致 DoS
  - **级别 / 商业修复版本**：Medium / 5.3.51+
  - **受影响模块与核心代码**：`spring-web`、`spring-webflux`（`AbstractMappingContentNegotiationStrategy.java`、`PathExtensionContentNegotiationStrategy.java`、`ParameterContentTypeResolver.java`）
  - **漏洞描述与触发条件**：Spring MVC / WebFlux 启用参数或映射型内容协商时，通过 `handleNoMatch` / `MediaTypeFactory` 兜底解析出的媒体类型会被写入共享映射缓存，攻击者构造大量不同参数值可导致内存无界增长及异常信息泄露非配置类型。
  - **修复要点**：停止将兜底解析的媒体类型加入已注册映射；WebFlux `ParameterContentTypeResolver` 改为不可变映射并禁止带 `.` 的未注册 key 走 `MediaTypeFactory`；`PathExtensionContentNegotiationStrategy` 通过只读 `mime.types` 查找保持 `ContentNegotiatingViewResolver` 兼容性。
  - **参考公告**：https://spring.io/security/cve-2026-59398

- [x] **CVE-2026-59418** — WebFlux `StringDecoder` 超限时池化 `DataBuffer` 内存泄漏
  - **级别 / 商业修复版本**：Medium / 5.3.51+
  - **受影响模块与核心代码**：`spring-core`（`spring-core/src/main/java/org/springframework/core/codec/StringDecoder.java`）
  - **漏洞描述与触发条件**：WebFlux 以流式按行解码文本请求体且自定义 `maxInMemorySize` 小于服务端缓冲块大小时，触发 `DataBufferLimitException` 后未正确释放已切分的池化 `DataBuffer`（及可能双重释放源缓冲区），长期请求导致内存耗尽 DoS。
  - **修复要点**：修正 `StringDecoder.processDataBuffer` 在发生异常时释放已切分的 `slice` 和暂存结果列表，并将源 `buffer` 统一交由 `doOnDiscard` 单次释放。
  - **参考公告**：https://spring.io/security/cve-2026-59418

- [x] **CVE-2026-59430** — SpEL `SimpleEvaluationContext` 默认反射式类型转换绕过受限上下文限制
  - **级别 / 商业修复版本**：Medium / 5.3.51+
  - **受影响模块与核心代码**：`spring-expression`（`spring-expression/src/main/java/org/springframework/expression/spel/support/SimpleEvaluationContext.java`）
  - **漏洞描述与触发条件**：使用默认类型转换器的 `SimpleEvaluationContext` 求值不可信 SpEL 表达式时，依赖 `DefaultConversionService` 中的 `ObjectToObjectConverter` / `IdToEntityConverter` 仍可能通过隐式类型转换反射调用任意目标类型的构造函数、`valueOf`/`of`/`from`/`find<Entity>` 静态方法或 `to<Target>` 实例方法。
  - **修复要点**：`SimpleEvaluationContext` 默认使用移除 `Object -> Object` 反射转换器的受限 `DefaultConversionService`，新增 `Builder#withConverter(...)` 用于显式注册转换器，并提供 `spring.expression.reflectiveConversion` 兼容开关。
  - **参考公告**：https://spring.io/security/cve-2026-59430

- [x] **CVE-2026-59431** — SpEL 集合选择操作符绕过 `maxOperations` 限制导致 DoS
  - **级别 / 商业修复版本**：Medium / 5.3.51
  - **受影响模块与核心代码**：`spring-expression`（`Selection.java`、`OperatorBetween.java`、`Projection.java`）
  - **漏洞描述与触发条件**：允许求值不可信 SpEL 表达式时，攻击者可利用集合选择操作符（`?[...]`、`^[...]`、`$[...]`）对每个被遍历元素执行的比较/筛选工作未被逐个计入 `maxOperations` 上限，从而绕过 `CVE-2026-41850` 引入的操作次数限制并消耗大量 CPU（本分支已在第 4 批随 `CVE-2026-41850` 一并纳入完整 `state.trackOperation()` 计数修复，并通过 `SelectionAndProjectionTests` 与 `EvaluationTests` 回归验证）。
  - **修复要点**：在 `Selection` 遍历 `Map`/`Iterable`/数组每个元素进入子表达式求值前立即调用 `state.trackOperation()`，并在 `OperatorBetween` / `Projection` 逐项操作中计入次数。
  - **参考公告**：https://spring.io/security/cve-2026-59431

---

## 四、Low（低危，7 项）

- [x] **CVE-2026-22735** — Server-Sent Events（SSE）字段未校验换行导致流破坏
  - **级别 / 商业修复版本**：Low / 5.3.50
  - **受影响模块与核心代码**：`spring-web`、`spring-webmvc`（`SseUtils.java`、`ServerSentEvent.java`、`ServerSentEventHttpMessageWriter.java`、`SseEmitter.java`）
  - **漏洞描述与触发条件**：SSE 的 `id` / `event` / `name` 字段或文本 `data` / `comment` 包含未转义的 CR/LF 换行符时，可能破坏 SSE 事件帧边界并伪造额外事件字段（本分支此前已随 `SseUtils` 与 `CVE-2026-59313` 一并具备防护，本次补全清单记录并验证回归测试）。
  - **修复要点**：通过 `SseUtils.assertNoLineSeparator` 拒绝含 `\r`/`\n` 的 `id`/`event`/`name`，并通过 `SseUtils.appendFieldValue` 将多行 `data`/注释按行拆分为合法 SSE 前缀行。
  - **参考公告**：https://spring.io/security/cve-2026-22735

- [x] **CVE-2026-22741** — 静态资源 `Accept-Encoding` 解析不一致导致缓存投毒
  - **级别 / 商业修复版本**：Low / 5.3.48+
  - **受影响模块与核心代码**：`spring-webmvc`、`spring-webflux`（`CachingResourceResolver.java`、`EncodedResourceResolver.java`）
  - **漏洞描述与触发条件**：启用静态资源链缓存和编码资源解析（如 gzip/br）时，对 `Accept-Encoding` 头的解析不一致可使攻击者污染资源缓存，返回错误编码的内容。
  - **修复要点**：规范化编码类型及缓存键生成，只缓存标准合法的编码变体。
  - **参考公告**：https://spring.io/security/cve-2026-22741

- [x] **CVE-2026-41848** — `AntPathMatcher` 正则表达式拒绝服务（ReDoS）
  - **级别 / 商业修复版本**：Low / 5.3.49
  - **受影响模块与核心代码**：`spring-core`（`spring-core/src/main/java/org/springframework/util/AntPathMatcher.java`）
  - **漏洞描述与触发条件**：当不可信输入被直接或间接作为模式（pattern）传入 `AntPathMatcher.match` / `matchStart` / `extractUriTemplateVariables` 时，特定通配符组合可引发指数级正则回溯（ReDoS）。
  - **修复要点**：对传入模式中的冗余通配符进行归一/限制复杂度，或重构易回溯子正则。
  - **参考公告**：https://spring.io/security/cve-2026-41848

- [x] **CVE-2026-41852** — SpEL 受限上下文中属性访问允许调用无参方法
  - **级别 / 商业修复版本**：Low-Medium / 5.3.49
  - **受影响模块与核心代码**：`spring-expression`（`spring-expression/src/main/java/org/springframework/expression/spel/support/ReflectivePropertyAccessor.java`）
  - **漏洞描述与触发条件**：在只读或受限的 SpEL 求值上下文中，属性访问器仍可能错误地解析并调用无参（甚至返回 `void` 且带副作用的）方法。
  - **修复要点**：收紧 `ReflectivePropertyAccessor`（及其只读/受限配置）对非标准 getter 的方法解析，禁止意外触发非只读无参方法。
  - **参考公告**：https://spring.io/security/cve-2026-41852

- [x] **CVE-2026-59313** — Spring MVC 函数式端点 `ServerResponse.sse()` 纯文本 SSE 流破坏
  - **级别 / 商业修复版本**：Low / 5.3.50
  - **受影响模块与核心代码**：`spring-webmvc`（`spring-webmvc/src/main/java/org/springframework/web/servlet/function/ServerResponse.java` 及对应 `SseBuilder` 实现）
  - **漏洞描述与触发条件**：Spring MVC 函数式端点使用 `ServerResponse.sse()` 向共享流发送纯文本 SSE 数据且部分内容可控时，未对换行符（CR/LF）做转义或拒绝，可能破坏 SSE 帧结构或注入伪造事件。
  - **修复要点**：在 SSE 纯文本数据写入时正确处理或转义多行 `data:` 字段，防止注入额外事件帧边界。
  - **参考公告**：https://spring.io/security/cve-2026-59313

- [x] **CVE-2026-59314** — `Content-Disposition` 未过滤 CRLF 导致 HTTP 响应拆分
  - **级别 / 商业修复版本**：Low / 5.3.50
  - **受影响模块与核心代码**：`spring-web`（`spring-web/src/main/java/org/springframework/http/ContentDisposition.java`）
  - **漏洞描述与触发条件**：使用包含 `\r` / `\n` 的不可信文件名构造 `Content-Disposition` 响应头时，可能导致 HTTP 响应拆分（Response Splitting）。
  - **修复要点**：在构建/序列化 `ContentDisposition` 文件名和参数时拒绝或剥离 CR/LF 控制字符。
  - **参考公告**：https://spring.io/security/cve-2026-59314

- [x] **CVE-2026-59429** — `PathPattern` 正则表达式拒绝服务（ReDoS）
  - **级别 / 商业修复版本**：Low / 5.3.51+
  - **受影响模块与核心代码**：`spring-web`（`CaptureVariablePathElement.java`、`RegexPathElement.java`、`MaxAttemptsCharSequence.java`）
  - **漏洞描述与触发条件**：`PathPattern` 路由映射包含带自定义正则约束的 `{name:regex}` 路径变量时，若正则本身存在灾难性回溯风险，恶意请求路径可消耗大量 CPU 引发 ReDoS。
  - **修复要点**：引入包级私有的 `MaxAttemptsCharSequence` 装饰器，在 `CaptureVariablePathElement` 与 `RegexPathElement` 执行正则匹配时将单次匹配字符访问次数限制在 `1,000,000` 次以内（与 `AntPathMatcher` 对齐）。
  - **参考公告**：https://spring.io/security/cve-2026-59429

---

## 五、已排除的 6.x / 7.x 专属 CVE（5.3.39 不存在对应组件）

以下 2026 年 Spring Framework CVE 经查证对应的类/特性是在 `6.0+` / `6.1+` 之后引入的，本仓库 `5.3.39` 中不存在对应代码：

| CVE 编号 | 漏洞标题 | 排除原因（`5.3.39` 核查结果） |
| --- | --- | --- |
| `CVE-2026-47883` | `UrlHandlerFilter` 开放重定向 | `UrlHandlerFilter` 为 Spring 6.2 新增类，`5.3.39` 中无此类 |
| `CVE-2026-59394` | `UrlHandlerFilter` 开放重定向后续 | 同上，`5.3.39` 中无 `UrlHandlerFilter` |
| `CVE-2026-47885` | `PartEventHttpMessageReader` 忽略 `maxPartSize` | `PartEventHttpMessageReader` 为 Spring 6.0 新增类，`5.3.39` 中无此类 |
| `CVE-2026-47889` | `JettyCoreServerHttpResponse` 丢失 `SameSite` | Jetty 12 Core 适配器为 Spring 6.1+ 新增，`5.3.39` 为 Jetty 9 |
| `CVE-2026-47890` | `FragmentsRendering` SSE 片段流破坏 | `FragmentsRendering` 为 Spring 6.2 新增类，`5.3.39` 中无此类 |
| `CVE-2026-59419` | HTTP Client Micrometer Observation DoS | `ClientRequestObservationConvention` / Observation 集成为 Spring 6.0+ 新增 |

---

## 六、建议分批修复顺序（供后续逐批推进）

1. **第 1 批（高危核心与入口阻断）**：`CVE-2026-47884`、`CVE-2026-47892`、`CVE-2025-41249`、`CVE-2026-41855`
2. **第 2 批（静态资源与路径解析）**：`CVE-2024-38816`、`CVE-2024-38819`、`CVE-2025-41242`、`CVE-2026-41842`、`CVE-2026-41843`、`CVE-2026-41841`、`CVE-2026-22745`、`CVE-2026-22741`
3. **第 3 批（`DataBinder` 数据绑定）**：`CVE-2024-38820`、`CVE-2025-22233`、`CVE-2026-59374`、`CVE-2026-59282`
4. **第 4 批（SpEL 表达式引擎）**：`CVE-2026-41849`、`CVE-2026-41850`、`CVE-2026-41851`、`CVE-2026-41852`、`CVE-2026-47886`、`CVE-2026-59283`
5. **第 5 批（视图、XSS、开放重定向、SSRF 与 SSE）**：`CVE-2026-22737`、`CVE-2026-41844`、`CVE-2026-41845`、`CVE-2026-41846`、`CVE-2026-41847`、`CVE-2026-41854`、`CVE-2026-47887`、`CVE-2026-59281`、`CVE-2026-59313`
6. **第 6 批（Multipart、XML、HTTP 头与会话）**：`CVE-2024-38828`、`CVE-2025-41234`、`CVE-2026-59314`、`CVE-2026-22740`、`CVE-2026-41839`、`CVE-2026-41840`、`CVE-2026-41853`、`CVE-2026-59389`、`CVE-2026-47891`、`CVE-2026-59393`
7. **第 7 批（WebSocket / STOMP / RSocket）**：`CVE-2025-41254`、`CVE-2026-41838`、`CVE-2026-47888`、`CVE-2026-59390`、`CVE-2026-59391`、`CVE-2026-59392`
8. **第 8 批（核心基础工具）**：`CVE-2026-41848`
9. **第 9 批（补遗核查与补充修复）**：`CVE-2026-22735`（经核查已在先前 SSE 加固中修复并补充记录）、`CVE-2026-59431`（经核查已在第 4 批 `CVE-2026-41850` 中同步修复并补充记录与回归验证）、`CVE-2026-47893`、`CVE-2026-59280`、`CVE-2026-59398`、`CVE-2026-59418`、`CVE-2026-59429`、`CVE-2026-59430`
