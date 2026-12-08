
# 🗄️ Day 1 - Phase 3：JPA 篇（实体、仓库与事务）

## 一、JPA 实体（Entity）映射

通过 JPA 将 Java 对象映射为 MySQL 中的表：

```java
@Data
@NoArgsConstructor // JPA 规范强制要求实体必须有无参构造器
@AllArgsConstructor
@Entity // 声明为 JPA 实体
@Table(name = "article")
public class Article {

    @Id // 主键
    @GeneratedValue(strategy = GenerationType.IDENTITY) // 交给 MySQL 自增
    private Long id;

    @Column(nullable = false, length = 50)
    private String title;

    // 长文本必须指定 TEXT，否则默认 varchar(255) 会被截断
    @Column(nullable = false, columnDefinition = "TEXT")
    private String content;

    private Integer likes;
    private Integer views;
    private Integer comments;
}
```

---

## 二、JPA 仓库（Repository）与动态代理（面试高频）

```java
public interface ArticleRepository extends JpaRepository<Article, Long> {
}
```
**空接口为什么能用？**
*   因为 `@EnableJpaRepositories`（Spring Boot JPA 自动配置默认开启）会扫描继承 `JpaRepository` 的接口。
*   Spring 在启动时，利用 **JDK 动态代理** 在内存中生成该接口的实现类，并注册为 Bean。
*   代理对象拦截 `save` / `findById` 等方法，将其翻译成底层的 `EntityManager` 操作或 SQL 语句。

### 方法名解析魔法
Spring Data JPA 支持通过方法名自动推导 SQL：
*   `findByTitle(String title)` -> `where title = ?`
*   `findTop10ByOrderByHotScoreDesc()` -> `order by hot_score desc limit 10`
*   **特性**：解析发生在**启动期**，若属性名拼错（如 `findByTitel`），应用直接启动失败，不会拖到运行期才报错。

---

## 三、事务方法（`@Transactional`）与 AOP 机制

### 1. 核心作用
保证一组数据库操作具有**原子性**（要么全部成功，要么全部失败）。

### 2. 底层实现原理（CGLIB 动态代理）
`@Transactional` 本身没有业务逻辑，全靠 Spring AOP 实现：
1.  Spring 启动时，发现有 `@Transactional`，会使用 **CGLIB** 生成一个**代理类**（Proxy）。
2.  容器注入给 Controller 的实际上是这个**代理对象**。
3.  当你调用方法时，代理类在方法执行前后插入代码：
    *   **执行前**：向数据库发送 `BEGIN;`（开启事务）。
    *   **执行成功**：发送 `COMMIT;`（提交事务）。
    *   **执行抛异常**：发送 `ROLLBACK;`（回滚事务）。

### 3. 常见事务失效的坑（避坑指南）
1.  **同类内部调用失效**：`A()` 方法调用同类内的 `B()`（`B` 上有注解）。因为用的是 `this.B()`，绕过了代理对象，事务失效。
2.  **异常被吞**：如果代码里 `try-catch` 捕获了异常没有抛出，Spring 以为执行成功，会照常 `COMMIT`。
3.  **默认只回滚 RuntimeException**：默认只对运行时异常（RuntimeException）和 Error 回滚。受检异常（Exception）需要配置 `@Transactional(rollbackFor = Exception.class)`。
