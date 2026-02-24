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