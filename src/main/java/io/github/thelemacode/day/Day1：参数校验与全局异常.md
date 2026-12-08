# 🛡️ Day 1 - Phase 2 学习总结：参数校验与全局异常

## 1. 参数校验 (@Valid)
*   **规则声明**：在 Model 类（如 `Article`）的字段上使用 `@NotBlank`、`@Size` 等注解声明规则。
*   **规则触发**：在 Controller 方法参数前加上 `@Valid` 注解。
*   **执行机制**：Spring 在进入方法体之前会拦截并校验数据。如果失败，直接抛出 `MethodArgumentNotValidException`，**方法体内的代码不会执行**。

## 2. 全局异常处理 (@RestControllerAdvice)
*   **设计思想**：利用 AOP 思想，Spring 框架在底层为所有请求套了一个“大 try-catch”。业务层不需要写 try-catch，遇到错误直接 `throw`。
*   **核心机制**：`@RestControllerAdvice` 会扫描项目中所有带 `@ExceptionHandler` 注解的方法。
*   **类型匹配**：当底层抛出异常时，Spring 会判断异常类型，自动路由到 `@ExceptionHandler` 指定了对应类型的方法，将其翻译成友好的 JSON 返回给前端（如 400 或 404 状态码）。

## 3. Java 原生异常机制回顾
*   异常一旦抛出，**当前方法的后续代码立即终止**。
*   如果没有被捕获（catch），异常会沿着调用栈向上抛（比如从 Service 抛给 Controller）。
*   全局异常处理器就是位于最外层、负责接住所有漏网之鱼的“终极 catch 块”。

## 4. 多阶段共存：组件扫描 (@ComponentScan)
*   **问题**：在同一个项目中保留了不同阶段（如 `phase1` 和 `phase2`），如果存在同名的 `@Controller` 或 `@Service`，启动时会报 `BeanDefinitionStoreException` 冲突。
*   **解决方案**：使用按需扫描。在启动类上修改注解：
    `@SpringBootApplication(scanBasePackages = "io.github.thelemacode.springbootlearning.day1.phase2")`
*   **作用**：限定 Spring Boot 只扫描该指定包下的组件，既隔离了不同阶段，又避免了 Bean 重名冲突。