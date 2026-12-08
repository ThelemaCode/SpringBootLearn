# 🗄️ Day 1 - Phase 3：MySQL 篇

## 一、WSL2 网络环境（镜像网络模式）
当前系统开启了 WSL2 的**镜像网络模式**，Windows 和 WSL2 共享网络接口。
*   **核心结论**：在 IDEA 中连接 WSL2 里的 MySQL，**不需要使用 `172.x.x.x` 这种虚拟 IP，直接使用 `127.0.0.1` 即可。**
*   **优势**：不会因为电脑重启导致 IP 变动而连接失败。

## 二、Linux (Ubuntu) MySQL 标准登录与设密流程

### 1. 初始登录（免密）
Linux 下通过 apt 安装的 MySQL，root 用户默认使用 `auth_socket` 插件认证，即通过系统权限直接进入，无需密码：
```bash
sudo mysql
```

### 2. 设置密码并切换认证方式
进入 `mysql>` 控制台后，将 root 用户的认证方式改为常规的密码认证，并设置固定密码：
```sql
-- 切换为密码认证并设置密码
ALTER USER 'root'@'localhost' IDENTIFIED WITH mysql_native_password BY '你的密码';

-- 刷新权限表，让密码修改立即生效
FLUSH PRIVILEGES;

EXIT;
```

### 3. 后续标准登录
设置密码后，`sudo mysql` 免密通道即告关闭。以后统一使用以下命令登录：
```bash
mysql -u root -p
```

### 4. 开放网络连接（供 Windows 访问）
MySQL 默认只允许本地连接，需修改配置文件，允许所有 IP 访问：
```bash
sudo nano /etc/mysql/mysql.conf.d/mysqld.cnf
```
找到 `bind-address = 127.0.0.1`，修改为 `bind-address = 0.0.0.0`（或直接注释掉该行）。
重启 MySQL 生效：
```bash
sudo service mysql restart
```

---

## 三、Spring Boot 数据源标准配置

在 `application.yaml` 中配置连接信息（匹配上述的 `root` 账号和 `127.0.0.1`）：

```yaml
spring:
  datasource:
    # 注意：JDBC 的字符集参数必须写 UTF-8（不能写 utf8mb4），MySQL驱动会自动映射
    url: jdbc:mysql://127.0.0.1:3306/springboot_learn?useUnicode=true&characterEncoding=UTF-8&serverTimezone=Asia/Shanghai&allowPublicKeyRetrieval=true
    username: root
    password: 你的密码
    driver-class-name: com.mysql.cj.jdbc.Driver

  jpa:
    hibernate:
      ddl-auto: update # 自动更新表结构
    show-sql: true
    properties:
      hibernate:
        format_sql: true
```

### 💡 JDBC URL 参数避坑指南：
*   `useUnicode=true&characterEncoding=UTF-8`：防止中文乱码。
*   `serverTimezone=Asia/Shanghai`：避免时区不一致导致时间相差 8 小时。
*   `allowPublicKeyRetrieval=true`：解决 MySQL 8 默认加密连接报错（`Public Key Retrieval is not allowed`）。

---

## 四、自增主键的底层逻辑（面试高频）

MySQL 的 `AUTO_INCREMENT` 底层维护了一个**独立的计数器**，而不是依靠当前表里的数据条数。

1. **只增不退**：一旦分配了 ID，计数器就 +1。即使你删除了最后一条数据，下次插入的 ID 也会继续往前走，**绝不回退复用**。
2. **跳号不占空间**：事务回滚、批量插入等情况会导致 ID 跳号（如 1, 2, 4）。跳过的 ID 不会在磁盘上留“墓碑”或占位符，只存在于内存/redo log 的计数器中，**不会产生空间浪费**。
3. **持久化**：MySQL 8.0 以后，计数器被持久化到了 redo log，重启后直接恢复，不会因为删除末尾数据而重头计算。