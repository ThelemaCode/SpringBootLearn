# 🗄️ Day 1 - Phase 3：数据持久化 (Spring Data JPA)

## 🎯 阶段目标
将内存中的 `ConcurrentHashMap` 替换为真实的 MySQL 数据库，实现数据的持久化存储。

## 📝 核心任务
1.  **引入依赖**：在 `pom.xml` 加入 JPA 和 MySQL 驱动。
2.  **配置数据源**：在 `application.yml` 配置数据库连接信息，并开启 SQL 打印。
3.  **实体映射 (Entity)**：使用 `@Entity` 将 `Article` 类映射为数据库表。
4.  **数据访问 (Repository)**：继承 `JpaRepository` 接口，获得开箱即用的 CRUD 能力。
5.  **重构 Service**：注入 Repository，替换之前的 Map 逻辑。

## ⚠️ 前置准备
请确保你本地（或测试服务器）已经安装了 MySQL 数据库，并新建了一个空的数据库，例如 `create database springboot_learn;`。