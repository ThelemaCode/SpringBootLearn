# Spring Boot 根目录核心文件说明

## 📦 1. Maven 构建体系
* **`../../../../../../../pom.xml`**：Maven 的核心配置文件，声明项目依赖（如 Spring Web）与打包构建方式。
*   **`mvnw` / `mvnw.cmd`**：Maven 包装器脚本（Mac/Linux 与 Windows 版）。即使电脑没装 Maven，也能通过运行它来构建项目。
*   **`.mvn`**：包装器的配置目录，里面的文件包含了**包装器版本**和**Maven 下载链接**。
> 💡 **Maven 包装器**：`mvnw` + `mvnw.cmd` + `.mvn` 组合在一起，构成了项目自带的“便携版 Maven”。
> 
> 💡 **IDEA 捆绑 Maven**：IDEA 软件内置的 Maven，可直接在设置中指定 `settings.xml` 和本地仓库路径（无需依赖包装器）。
> 
> 💡 **两者二选一**

## ⚙️ 2. Maven 配置文件 (`settings.xml`)
*   **位置**：通常位于 `C:\Users\用户名\.m2\` 或自定义目录（如 `D:\Project\Maven\`）。
*   **作用**：Maven 的全局/用户级配置。主要用于**配置国内镜像加速**（如阿里云）、**修改本地仓库存储位置**（避免占用 C 盘）以及配置网络代理等。

## 🌐 3. Git 版本控制
* **`../../../../../../../.gitignore`**：Git 忽略配置，防止本地无关文件（如 `../../../../../../../target`、`.idea/` 等）被误提交到 GitHub。模板默认的：上传pom.xml, src/, 包装器（但.mvn/只有maven-wrapper.properties会上传）。
*   **`.gitattributes`**：Git 属性配置，统一跨系统的换行符（解决 Win/Mac 换行差异），防止脚本乱码。

## 📖 4. 帮助文档
* **`../../../../../../../HELP.md`**：Spring 官方生成的说明文档，包含官方文档链接与基础使用指引。没什么用。

## 🚀 5. 快速构建：模板的使用流程
1.  **生成模板**：访问 `start.spring.io`（Spring Initializr）按需勾选依赖，下载并解压项目压缩包。
2.  **导入项目**：打开 IDEA，选择 `Open` 并选中解压后的项目根目录。
3.  **自动构建**：只要 IDEA 的 Maven 配置正确（如使用捆绑版 Maven 并配好 `settings.xml`），且网络正常，IDEA 就能快速拉取依赖并完成自动构建。