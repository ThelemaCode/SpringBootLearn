
# 🗄️ Day 1 - Phase 3：标准化 Result 与 DTO 篇

## 一、统一响应格式（Result<T>）

为了让前端能够用统一的标准处理所有接口的返回，避免有的接口返回实体、有的返回 Map 导致的解析灾难。

```java
@Data
public class Result<T> {
    private Integer code;
    private String message;
    private T data;

    public static <T> Result<T> success(T data) {
        Result<T> r = new Result<>();
        r.setCode(200);
        r.setMessage("success");
        r.setData(data);
        return r;
    }

    public static <T> Result<T> error(Integer code, String message) {
        Result<T> r = new Result<>();
        r.setCode(code);
        r.setMessage(message);
        r.setData(null);
        return r;
    }
}
```

配合 `@RestControllerAdvice` 全局异常处理器，无论是成功还是失败（400/404），前端收到的 JSON 结构永远一致。

---

## 二、数据传输对象（DTO）与拒绝“实体暴露”

**业界核心原则：绝对不要直接用数据库实体（Entity）接收前端传来的 JSON。**

### 为什么不能用 Entity 直接接参？
1. **安全漏洞**：前端可能恶意传入 `id`（覆盖数据）、`hotScore`（刷榜单）。
2. **默认值失效坑**：如果 Entity 上加了 Lombok 的 `@AllArgsConstructor`，Jackson 在反序列化时，如果 JSON 中缺少某些字段，可能会直接往全参构造器里传 `null`，导致你写在实体里的初始值（如 `private Integer hotScore = 0;`）被无情覆盖成 `null`，最终写库时报 `Column cannot be null`。

### 正确做法：使用 DTO
```java
@Data
public class ArticleCreateRequest {
    @NotBlank(message = "标题不能为空")
    @Size(max = 50, message = "标题长度不能超过50个字符")
    private String title;

    @NotBlank(message = "内容不能为空")
    private String content;

    // 只放允许前端传的字段
    private Integer views; 
}
```

---

## 三、Service 层的防御性编程（兜底）

接收前端参数后，不要直接存库，在 Service 层进行安全转换和强制兜底：

```java
public Article createArticle(ArticleCreateRequest request) {
    // 1. 自己 new 一个纯正的 Entity
    Article article = new Article();
    
    // 2. 只取 DTO 里允许的字段
    article.setTitle(request.getTitle());
    article.setContent(request.getContent());
    
    // 3. 后端强行掌控系统字段默认值（前端传什么都不管用）
    article.setLikes(0);
    article.setComments(0);
    article.setHotScore(0);
    
    // 4. 处理可选字段
    article.setViews(request.getViews() != null ? request.getViews() : 0);

    return articleRepository.save(article);
}
```

### 💡 架构总结
*   **DTO**：负责和前端打交道，做参数校验（`@Valid`）。
*   **Entity**：只负责和数据库打交道，纯数据映射。
*   **Controller**：只负责路由和收包。
*   **Service**：负责业务逻辑，手动将 DTO 映射为 Entity，防御性兜底。
