# 図書管理システム
Servlet + MyBatis + Thymeleaf を使用して開発された図書管理システムです。図書館管理者向けの基本的な業務をサポートし、以下の機能を提供します。

## 主な機能
1. 管理者認証：管理者のログイン・ログアウト機能（管理画面へのアクセスはログイン後のみ許可）
2. 図書管理：図書一覧の閲覧（貸出状況の表示を含む）、図書の追加・削除
3. 学生管理：学生情報の一覧閲覧
4. 貸出管理：全貸出履歴の閲覧、新規貸出情報の登録

## 使用技術
- バックエンド：Servlet
- ORMフレームワーク：MyBatis
- フロントエンドテンプレート：Thymeleaf

## 待更新的计划

[ ] 多语言：实现中日英 三语显示
[ ] 借阅时间的格式修改 ： 如何根据根据当地的实现 动态调整 
    - 描述：日本就是按照 和历显示 中国就是 年月日
[x] 如何开启mybatis日志
[ ] 如何在console.log添加日志 （尝试了好像不行）
[ ] 书籍列表信息 怎么分页？
[ ] 书籍管理页面中的模糊查询


## 那这里怎么实现点击刷新使得那行红字没有呢

你的思路是对的，但这里有个关键点：

`Context`（Thymeleaf 的上下文）和 `HttpSession` 是两个完全不同的东西。

- `failure` 是 Thymeleaf 模板渲染时的**临时变量**，只在当前这次响应中有效，渲染完成后就销毁了，不会带到下一次请求。
- 真正需要清理的是 `HttpSession` 里的 `login-failure` 标记，而你已经在代码里做了：
  ```java
  if(req.getSession().getAttribute("login-failure") != null){
      context.setVariable("failure", true);
      req.getSession().removeAttribute("login-failure"); // 这里已经清理了 Session 里的标记
  }
  ```

所以，**不需要再去“remove” Thymeleaf 的 Context 变量**，因为它本来就是一次性的。

---

### 为什么刷新后红字还在？

问题出在你“手动退回到登录界面”这个操作上：

1.  **登录失败**：Servlet 在 Session 里设置了 `login-failure`，然后渲染了带红字的页面。
2.  **登录成功**：Servlet 验证通过，重定向到管理页面，此时 Session 里的 `login-failure` 已经被清理了。
3.  **手动后退**：浏览器显示的是**登录失败那次的缓存页面**，而不是重新向服务器请求新的登录页。所以红字还在，这是浏览器缓存的问题，不是服务器端 Session 的问题。
4.  **刷新页面**：这时候才会真正重新向服务器发送请求。因为 `login-failure` 已经被清理，所以新的响应里 `failure` 变量为 `false`，红字就不会出现了。

---

### 优化建议

为了彻底避免浏览器缓存带来的问题，你可以在登录相关的 Servlet 中添加响应头，禁止浏览器缓存登录页面：

```java
// 在 doGet 和 doPost 方法开头添加
resp.setHeader("Cache-Control", "no-cache, no-store, must-revalidate"); // 禁止缓存
resp.setHeader("Pragma", "no-cache");
resp.setDateHeader("Expires", 0);
```

这样，当用户点击后退按钮时，浏览器会强制向服务器重新请求登录页，而不是显示缓存的旧页面。

---

总结一下：
- 你的代码逻辑是正确的，已经在渲染后清理了 Session 中的 `login-failure`。
- 刷新后红字消失，说明服务器端逻辑正常。
- 后退时看到红字是浏览器缓存导致的，通过添加响应头可以解决。

要不要我帮你把这段禁止缓存的代码直接加到你的登录 Servlet 里？



index.html 
全局搜索 th: 记得改回来


**mybatis注册mapper的时候直接扫包就不会忘记出错了，老师提醒过但是老师没这么写**


## mybaits 追加日志的实现

目前只能实现 控制台打印日志

先看一下 bookmanage的实现  一个是 mybatis-config.xml 还有一个是 logging.properties
目前只能用<setting name="logImpl" value="STDOUT_LOGGING" /> 这个 
然后xml的配置是只能输出到控制台

logging.properties  写入主类之后 应该能放到文件里面

这个 logg.properties是 jul的配置
配置文件需要在类里面配置过
```java
LogManager manager = LogManager.getLogManager();
manager.readConfiguration(Resources.getResourceAsStream("logging.properties"));

```


你想把 MyBatis 的日志从控制台输出改为写入项目根目录的日志文件中，并且要求以追加（append）的方式写入，我会分步骤告诉你具体的实现方法，包括配置和代码调整。

### 核心思路
MyBatis 配置的 `STDOUT_LOGGING` 只是把日志输出到控制台，要写入文件需要借助 **Java 日志框架（如 Log4j2/Logback）** 来接管 MyBatis 的日志输出。这里推荐用简单易配置的 **Logback**（无需额外复杂依赖），步骤如下：

---

### 步骤 1：添加 Logback 依赖（Maven/Gradle）
首先在项目的 `pom.xml`（Maven）中添加 Logback 依赖（如果是 Gradle 可对应转换）：
```xml
<!-- Logback 核心依赖 -->
<dependency>
    <groupId>ch.qos.logback</groupId>
    <artifactId>logback-classic</artifactId>
    <version>1.4.8</version>
</dependency>
<dependency>
    <groupId>ch.qos.logback</groupId>
    <artifactId>logback-core</artifactId>
    <version>1.4.8</version>
</dependency>
```

---

### 步骤 2：修改 MyBatis 配置文件（mybatis-config.xml）
把原来的 `logImpl` 改为 `SLF4J`（让 MyBatis 把日志交给 SLF4J，由 Logback 接管）：
```xml
<settings>
    <!-- 改为 SLF4J 日志实现（对接 Logback） -->
    <setting name="logImpl" value="SLF4J" />
</settings>
```

---

### 步骤 3：添加 Logback 配置文件（关键）
在项目的 `resources` 目录下创建 `logback.xml` 文件，配置日志输出到项目根目录的 `mybatis.log` 文件，且开启追加模式：
```xml
<?xml version="1.0" encoding="UTF-8"?>
<configuration>
    <!-- 1. 定义日志输出格式 -->
    <appender name="FILE" class="ch.qos.logback.core.FileAppender">
        <!-- 日志文件路径：项目根目录下的 mybatis.log -->
        <!-- ${USER_DIR} 代表项目根目录，append="true" 开启追加模式（核心） -->
        <file>${USER_DIR}/mybatis.log</file>
        <!-- 开启追加模式（默认就是true，显式配置更清晰） -->
        <append>true</append>
        <!-- 编码器：设置日志格式和编码 -->
        <encoder>
            <pattern>%d{yyyy-MM-dd HH:mm:ss} [%thread] %-5level %logger{50} - %msg%n</pattern>
            <charset>UTF-8</charset>
        </encoder>
    </appender>

    <!-- 2. 配置 MyBatis 日志级别（DEBUG 能看到完整的 SQL 和参数） -->
    <logger name="org.apache.ibatis" level="DEBUG" additivity="false">
        <appender-ref ref="FILE" />
    </logger>
    <!-- 配置项目中 Mapper 接口的日志（能看到具体执行的 SQL） -->
    <logger name="com.book.dao" level="DEBUG" additivity="false">
        <appender-ref ref="FILE" />
    </logger>

    <!-- 3. 根日志配置 -->
    <root level="INFO">
        <appender-ref ref="FILE" />
    </root>
</configuration>
```

#### 配置说明：
- `${USER_DIR}`：自动识别项目根目录（比如你的项目路径是 `D:\project\book-system`，日志文件就会生成在 `D:\project\book-system\mybatis.log`）；
- `<append>true</append>`：强制开启追加模式，每次运行项目不会清空旧日志，只会在文件末尾新增内容；
- `<pattern>`：日志格式，包含「时间 + 线程 + 日志级别 + 类名 + 日志内容」，方便排查问题；
- `com.book.dao`：你的 Mapper 接口所在包名，配置这个能精准输出项目中执行的 SQL 日志。

---

### 步骤 4：验证效果
1. 重启项目，执行登录、查询图书等操作；
2. 到项目根目录下查看 `mybatis.log` 文件，会看到 MyBatis 的 SQL 日志（包括执行的 SQL、参数、返回结果）；
3. 多次操作后，日志会**追加**到文件末尾，不会覆盖原有内容。

---

### 补充说明（可选优化）
1. **如果想同时输出到控制台 + 文件**：
   在 `logback.xml` 中新增一个控制台输出的 appender，并在 logger 中引用：
   ```xml
   <!-- 控制台输出 Appender -->
   <appender name="CONSOLE" class="ch.qos.logback.core.ConsoleAppender">
       <encoder>
           <pattern>%d{yyyy-MM-dd HH:mm:ss} [%thread] %-5level %logger{50} - %msg%n</pattern>
           <charset>UTF-8</charset>
       </encoder>
   </appender>

   <!-- 在 logger 中同时引用 FILE 和 CONSOLE -->
   <logger name="org.apache.ibatis" level="DEBUG" additivity="false">
       <appender-ref ref="FILE" />
       <appender-ref ref="CONSOLE" />
   </logger>
   ```

2. **日志文件过大的处理**：
   如果日志文件会持续增大，可配置滚动日志（按大小/按时间分割），示例：
   ```xml
   <!-- 滚动文件 Appender（按大小分割，保留旧文件） -->
   <appender name="ROLLING_FILE" class="ch.qos.logback.core.rolling.RollingFileAppender">
       <file>${USER_DIR}/mybatis.log</file>
       <append>true</append>
       <!-- 滚动策略：文件超过 10MB 就分割，保留 10 个旧文件 -->
       <rollingPolicy class="ch.qos.logback.core.rolling.FixedWindowRollingPolicy">
           <fileNamePattern>${USER_DIR}/mybatis.%i.log</fileNamePattern>
           <minIndex>1</minIndex>
           <maxIndex>10</maxIndex>
       </rollingPolicy>
       <triggeringPolicy class="ch.qos.logback.core.rolling.SizeBasedTriggeringPolicy">
           <maxFileSize>10MB</maxFileSize>
       </triggeringPolicy>
       <encoder>
           <pattern>%d{yyyy-MM-dd HH:mm:ss} [%thread] %-5level %logger{50} - %msg%n</pattern>
           <charset>UTF-8</charset>
       </encoder>
   </appender>
   ```

---

### 总结
1. **核心步骤**：添加 Logback 依赖 → 修改 MyBatis 日志实现为 SLF4J → 配置 logback.xml 输出到项目根目录（开启 append=true）；
2. **关键配置**：`${USER_DIR}` 定位项目根目录，`<append>true</append>` 保证追加写入；
3. **扩展优化**：可配置同时输出控制台、滚动日志避免文件过大。

按照这个配置，MyBatis 的所有 SQL 日志都会以追加方式写入项目根目录的 `mybatis.log` 文件中，你可以直接复制配置文件使用，只需确认 `com.book.dao` 是你项目的 Mapper 包名即可~