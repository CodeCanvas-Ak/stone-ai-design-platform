# 基于大模型的石材设计智能化平台

> 面向石材定制行业的智能化设计网页平台，解决线下口述、手工绘图效率低的痛点

[![License: MIT](https://img.shields.io/badge/License-MIT-yellow.svg)](https://opensource.org/licenses/MIT)
[![Java Version](https://img.shields.io/badge/Java-21-orange.svg)](https://openjdk.org/)
[![Spring Boot](https://img.shields.io/badge/Spring%20Boot-3.5.7-green.svg)](https://spring.io/projects/spring-boot)
[![Vue Version](https://img.shields.io/badge/Vue-3.5.22-brightgreen.svg)](https://vuejs.org/)
[![Node Version](https://img.shields.io/badge/node-20.19%2B-blue.svg)](https://nodejs.org/)

---

## 📖 项目简介

基于大模型的石材设计智能化平台是一个面向石材定制行业的全栈 Web 应用，涵盖景观石材、纪念墓碑等品类。平台通过 2D 可视化设计与 AI 辅助设计能力，彻底解决了传统线下口述沟通、手工绘图效率低下的行业痛点。

**个人职责：**

- ✅ 大模型微调与集成
- ✅ Vue 3 前端全量开发
- ✅ Java 后端全量开发

---

## ✨ 功能特性

### 🎨 设计功能

- **2D 可视化设计器** - 拖拽式设计，实时预览
- **AI 辅助设计** - 自然语言交互，智能生成设计方案
- **素材库管理** - 丰富的石材纹理、基座、花瓶等素材
- **多语言支持** - 中文、英文、法语三语切换

### 👥 用户管理

- **多角色权限** - 管理员、分公司、销售、客户等多级权限
- **分公司管理** - 支持多分支机构独立运营
- **邮件验证** - 安全的注册与密码找回流程

### 💬 智能交互

- **实时聊天** - WebSocket 实时消息推送
- **设计助手** - AI 驱动的设计建议与优化
- **操作指令** - 自然语言转设计操作指令

### 📊 业务管理

- **订单管理** - 全流程订单跟踪
- **模板管理** - 设计模板复用
- **操作日志** - 完整的系统操作审计

---

## 🛠️ 技术栈

### 后端技术

| 技术             | 版本    | 说明           |
| ---------------- | ------- | -------------- |
| Java             | 21      | 核心开发语言   |
| Spring Boot      | 3.5.7   | 应用框架       |
| MyBatis-Plus     | 3.5.7   | ORM 框架       |
| PostgreSQL       | -       | 主数据库       |
| Redis            | -       | 缓存与会话存储 |
| Spring Mail      | -       | 邮件服务       |
| Spring WebSocket | -       | 实时通信       |
| Huawei OBS       | 3.25.10 | 对象存储服务   |

### 前端技术

| 技术       | 版本    | 说明        |
| ---------- | ------- | ----------- |
| Vue        | 3.5.22  | 前端框架    |
| TypeScript | 5.9.x   | 类型安全    |
| Vite       | 7.1.x   | 构建工具    |
| Pinia      | 3.0.x   | 状态管理    |
| Vue Router | 4.6.x   | 路由管理    |
| Vue I18n   | 11.2.x  | 国际化      |
| Three.js   | 0.181.x | 3D 渲染     |
| Axios      | 1.13.x  | HTTP 客户端 |

### 大模型相关

| 技术     | 说明         |
| -------- | ------------ |
| Qwen2-7b | 核心大模型   |
| MCP 协议 | 模型控制协议 |
| Python   | 模型服务脚本 |

---

## 📂 目录结构

```
stone/
├── backend/                 # Java 后端
│   ├── src/
│   │   ├── main/
│   │   │   ├── java/com/tombstone/backend/
│   │   │   │   ├── common/          # 公共模块
│   │   │   │   │   ├── annotation/  # 自定义注解
│   │   │   │   │   ├── aspect/      # AOP 切面
│   │   │   │   │   ├── db/          # 数据库相关
│   │   │   │   │   ├── exception/   # 异常处理
│   │   │   │   │   ├── response/    # 统一响应
│   │   │   │   │   ├── service/     # 公共服务
│   │   │   │   │   └── util/        # 工具类
│   │   │   │   └── config/          # 配置类
│   │   │   └── resources/
│   │   │       ├── sql/             # 数据库脚本
│   │   │       └── application.yaml # 配置文件
│   │   └── test/
│   ├── pom.xml
│   └── mvnw
├── frontend/                # Vue 前端
│   ├── src/
│   │   ├── api/             # API 接口
│   │   ├── assets/          # 静态资源
│   │   ├── components/      # 通用组件
│   │   ├── composables/     # 组合式函数
│   │   ├── i18n/            # 国际化
│   │   ├── router/          # 路由
│   │   ├── stores/          # Pinia 状态
│   │   ├── styles/          # 样式
│   │   ├── types/           # TypeScript 类型
│   │   ├── utils/           # 工具函数
│   │   ├── views/           # 页面组件
│   │   ├── App.vue
│   │   └── main.ts
│   ├── design_material_library/  # 设计素材库
│   ├── package.json
│   └── vite.config.ts
├── model/                   # 大模型相关
│   └── coze_service.py
├── docs/                    # 项目文档
├── scripts/                 # 脚本目录
├── logs/                    # 日志目录
├── downloads/               # 下载目录
└── README.md
```

---

## 📋 环境要求

### 后端环境

- **JDK**: 21+
- **Maven**: 3.8+
- **PostgreSQL**: 13+
- **Redis**: 6+

### 前端环境

- **Node.js**: 20.19+ 或 22.12+
- **npm**: 10+

---

## 🚀 快速开始

### 1. 数据库配置

#### PostgreSQL 配置

```sql
-- 创建数据库
CREATE DATABASE tombstone;

-- 执行初始化脚本（按顺序）
-- backend/src/main/resources/sql/ 目录下
1. roles.sql           -- 角色表
2. users.sql           -- 用户表
3. branches.sql        -- 分公司表
4. user_branch_roles.sql  -- 用户分公司角色关联表
5. used_invite_code.sql   -- 邀请码表
```

#### Redis 配置

确保 Redis 服务已启动，默认监听 `localhost:6379`

### 2. 后端启动

```bash
# 进入后端目录
cd backend

# 配置 application.yaml
# 编辑 src/main/resources/application.yaml
# 修改数据库、Redis、邮件、OBS 等配置

# Maven 编译
./mvnw clean install

# 启动应用
./mvnw spring-boot:run

# 或直接运行编译后的 JAR
java -jar target/backend-0.0.1-SNAPSHOT.jar
```

后端服务将启动在 `http://localhost:8080`

### 3. 前端启动

```bash
# 进入前端目录
cd frontend

# 安装依赖
npm install

# 启动开发服务器
npm run dev

# 构建生产版本
npm run build

# 类型检查
npm run type-check

# 代码格式化
npm run format
```

前端开发服务器将启动在 `http://localhost:5173`

---

## 📝 使用说明

### 用户注册与登录

1. 访问平台首页
2. 使用邮箱注册并验证
3. 登录后根据角色进入相应功能模块

### AI 设计流程

1. 进入设计页面
2. 在设计助手中输入自然语言需求（如："将字体放大一些"）
3. AI 自动理解并生成操作指令
4. 确认后应用到设计中

### 设计操作

- 拖拽素材到画布
- 调整位置、大小、颜色
- 实时预览效果
- 保存设计为模板或订单

---

## 📄 开源协议

本项目采用 [MIT 协议](LICENSE) 开源。

```
MIT License

Copyright (c) 2024 基于大模型的石材设计智能化平台

Permission is hereby granted, free of charge, to any person obtaining a copy
of this software and associated documentation files (the "Software"), to deal
in the Software without restriction, including without limitation the rights
to use, copy, modify, merge, publish, distribute, sublicense, and/or sell
copies of the Software, and to permit persons to whom the Software is
furnished to do so, subject to the following conditions:

The above copyright notice and this permission notice shall be included in all
copies or substantial portions of the Software.

THE SOFTWARE IS PROVIDED "AS IS", WITHOUT WARRANTY OF ANY KIND, EXPRESS OR
IMPLIED, INCLUDING BUT NOT LIMITED TO THE WARRANTIES OF MERCHANTABILITY,
FITNESS FOR A PARTICULAR PURPOSE AND NONINFRINGEMENT. IN NO EVENT SHALL THE
AUTHORS OR COPYRIGHT HOLDERS BE LIABLE FOR ANY CLAIM, DAMAGES OR OTHER
LIABILITY, WHETHER IN AN ACTION OF CONTRACT, TORT OR OTHERWISE, ARISING FROM,
OUT OF OR IN CONNECTION WITH THE SOFTWARE OR THE USE OR OTHER DEALINGS IN THE
SOFTWARE.
```

---

## 🌟 致谢

感谢所有为本项目做出贡献的开发者！

---

<p align="center">
  <b>Made with ❤️ for the stone design industry</b>
</p>
