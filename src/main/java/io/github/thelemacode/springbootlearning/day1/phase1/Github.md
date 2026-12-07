# GitHub 代码托管标准流程 (IDEA)

## 前置准备
*   **本地安装 Git**：确保电脑已安装 Git 并在 IDEA 中配置好路径。
*   **账号授权**：在 IDEA 中登录 GitHub 账号，并允许授权（OAuth 验证）。

## 标准操作步骤

### 第一步：本地提交 (Commit)
1. 在 IDEA 中编写完代码后，按下快捷键 `Ctrl + K`（Mac 为 `Cmd + K`）打开提交面板。
2. 勾选需要提交的文件。
3. 填写清晰的 Commit Message（如：`feat: 完成第一版文章接口`）。
4. 点击 **`Commit`**，将代码保存到本地仓库。

### 第二步：网页创建远程仓库 (GitHub)
1. 登录 GitHub 网页端，点击右上角 `+` 号，选择 **`New repository`**。
2. 填写仓库名称（如 `SpringBootLearn`），**不要**勾选初始化 README 或 .gitignore（保持空仓库）。
3. 点击 `Create repository`。
4. 在跳转后的页面中，复制 HTTPS 格式的仓库地址（即蓝色框内的链接），例如：
   `https://github.com/ThelemaCode/SpringBootLearn.git`

### 第三步：关联并推送到远程 (Push)
1. 回到 IDEA，按下快捷键 `Ctrl + Shift + K`（Mac 为 `Cmd + Shift + K`）打开推送面板。
2. 点击 **`Define remote`**（定义远程）。
3. 在 `URL` 输入框中粘贴刚才复制的 GitHub 仓库地址，点击 OK。
4. 如果在之前的 OAuth 步骤中已经完成授权，此时直接点击 **`Push`** 按钮即可。

### 验证结果
* 推送完成后，刷新 GitHub 网页，如果能看到你的项目文件和提交记录，说明整个流程圆满完成。