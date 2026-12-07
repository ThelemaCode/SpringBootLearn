# 🛡️ Day 1 - Phase 2：接口防御与全局异常处理

## 🎯 阶段目标
当前的接口处于“裸奔”状态：如果前端传入空数据，接口会照单全收；如果查询不存在的 ID，接口只会返回一个毫无意义的 `null`。本阶段旨在给接口穿上“防弹衣”，实现企业级的防御性编程。

## 📝 具体任务

### 1. 引入参数校验 (Validation)
*   **依赖**：引入 `spring-boot-starter-validation`。
*   **改造 Model**：在 `Article` 实体的 `title` 和 `content` 字段上添加 `@NotBlank` 和 `@Size` 注解。
*   **开启校验**：在 Controller 接收参数时，添加 `@Valid` 注解。

### 2. 统一异常处理 (Global Exception Handling)
*   **业务异常**：当查不到数据时，不在 Service 层返回 `null`，而是抛出标准的自定义异常（如 `ArticleNotFoundException`）。
*   **全局拦截**：使用 `@RestControllerAdvice` 拦截 Controller 层抛出的各种异常。
*   **标准化响应**：将参数校验失败（400）和资源不存在（404）的报错，统一转换为友好的 JSON 格式（如 `{"code": 400, "message": "标题不能为空"}`），避免直接向前端暴露 Java 的堆栈信息。

## ✅ 验收标准 (使用 curl 测试)
1. 发送空标题的 POST 请求，返回 400 状态码及错误提示。
2. 查询不存在的 GET 请求，返回 404 状态码及错误提示。