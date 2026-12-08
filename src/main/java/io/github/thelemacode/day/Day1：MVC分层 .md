# 🏗️ 基础骨架：标准 MVC 分层与注解

## 📦 Model 包 (数据实体层)
*   **作用**：存放数据实体类（与前端交互的 DTO 或数据库映射的 Entity）。
*   **标准实体特征**：一个纯粹的 POJO 类，包含业务数据字段，并配合 Lombok 使用三个核心注解：
    *   `@Data`：自动生成 Getter、Setter、`toString()` 等方法。
    *   `@NoArgsConstructor`：生成无参构造器（框架底层反射实例化时必备）。
    *   `@AllArgsConstructor`：生成全参构造器（方便手动创建对象传参）。

## ⚙️ Service 包 (业务逻辑层)
*   **作用**：存放业务逻辑代码，隔离 Controller 与底层数据访问。
*   **标准服务特征**：
    *   类上添加 `@Service` 注解，将其声明为 Spring Bean。
    *   **生命周期**：项目启动时由 Spring IoC 容器实例化，**默认采用单例模式（Singleton）**在全局共享。
    *   **职责**：承载系统的核心服务函数，进行复杂的业务规则处理与数据加工。

## 🛣️ Controller 包 (接口路由层)
*   **作用**：接收外部 HTTP 请求，定义 API 路由，将请求转发给 Service 层并返回结果。
*   **标准路由特征**：
    *   `@RestController`：声明该类为 RESTful 风格的控制器，相当于 `@Controller` + `@ResponseBody`，自动将返回的对象序列化为 JSON。
    *   `@RequestMapping("/api/articles")`：定义该控制器下所有接口的**统一基础路径**。
    *   `@RequiredArgsConstructor`：Lombok 注解，为所有 `final` 字段生成构造器。**这是目前企业级开发中最推崇的依赖注入方式**，使代码更优雅。

---

## 🚀 接口测试：使用 curl 命令行

项目启动后，无需借助 Postman，直接在 PowerShell 终端使用 `curl.exe` 即可测试接口。

**1. 测试发布文章 (POST)**
```powershell
curl.exe -X POST http://localhost:8080/api/articles -H "Content-Type: application/json" -d '{\"title\":\"curl测试文章\",\"content\":\"测试内容\"}'
```
*   `-X POST`：指定 POST 方法。
*   `-H`：设置请求头，声明发送的是 JSON 格式。
*   `-d`：携带的请求体数据（PowerShell 中双引号需转义）。
*   **预期结果**：返回带有生成的 ID 和初始点赞数的 JSON 字符串。

**2. 测试获取文章 (GET)**
```powershell
curl.exe http://localhost:8080/api/articles/1
```
*   **预期结果**：直接返回刚才存入的那篇文章的 JSON 数据。