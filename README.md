# 星游社 · 游戏资讯与玩家社区平台

> Spring Boot 3 + Vue 3 全栈毕业设计。前端构建后由 Spring Boot 直接托管，单端口启动，部署简单。

[![Java](https://img.shields.io/badge/Java-21-orange.svg)]()
[![Spring Boot](https://img.shields.io/badge/Spring%20Boot-3.3.5-green.svg)]()
[![Vue](https://img.shields.io/badge/Vue-3.x-42b883.svg)]()
[![MySQL](https://img.shields.io/badge/MySQL-8.0-blue.svg)]()
[![License](https://img.shields.io/badge/license-MIT-lightgrey.svg)]()

---

## 项目简介

面向游戏玩家的综合社区平台，包含游戏资料库、资讯、攻略投稿、玩家论坛、评论互动、评分榜单、个人中心，以及一套完整的管理后台（内容审核、用户治理、数据看板）。

- **用户端**：首页聚合、游戏库、资讯、攻略、论坛、排行榜、全站搜索、个人中心
- **管理端**：数据看板、用户/游戏/资讯管理、攻略与帖子审核、评论管理、轮播图配置
- **权限模型**：游客 / 登录用户 / 管理员三级；JWT 无状态鉴权
- **内容治理**：攻略与帖子先审后发，审核留痕，可驳回、下架、恢复

🎬 **演示视频**：[B 站 - 星游社功能演示](https://www.bilibili.com/video/BV144yQzQEq5)

---

## 项目截图

| 首页（PC） | 登录页 |
| --- | --- |
| ![首页](docs/screenshots/home.png) | ![登录](docs/screenshots/login.png) |

移动端资讯列表：

| 移动端 |
| --- |
| ![移动端](docs/screenshots/news-mobile.png) |

---

## 技术栈

| 层次 | 技术 |
| --- | --- |
| 后端 | Spring Boot 3.3.5、Java 21、Spring Security 6、JWT、MyBatis-Plus 3.5.7、Jakarta Validation、Lombok |
| 数据库 | MySQL 8.0（utf8mb4） |
| 前端 | Vue 3、Vite、Vue Router、Pinia、Axios、Element Plus、ECharts |
| 构建 | Maven 3.9+、npm |

---

## 快速启动

### 环境要求

- JDK 21
- Maven 3.9+
- MySQL 8.0
- Node.js 18+（仅修改前端时需要）

### 1. 初始化数据库

```bash
mysql -u root -p < backend/src/main/resources/schema.sql
mysql -u root -p game_community < backend/src/main/resources/data.sql
```

或手动建库：`CREATE DATABASE game_community DEFAULT CHARACTER SET utf8mb4;`

### 2. 配置环境变量（PowerShell）

```powershell
$env:DB_HOST = "127.0.0.1"
$env:DB_PORT = "3306"
$env:DB_NAME = "game_community"
$env:DB_USERNAME = "root"
$env:DB_PASSWORD = "你的数据库密码"
$env:JWT_SECRET = "请填入32字节随机字符串的Base64编码"
```

### 3. 打包启动（单端口）

```bash
cd backend
mvn -DskipTests package
java -Dfile.encoding=UTF-8 -jar target/game-community-backend.jar
```

打开 **http://127.0.0.1:8080** 即可使用全部页面。

### 演示账号

| 角色 | 用户名 | 密码 |
| --- | --- | --- |
| 管理员 | `admin` | `123456` |
| 普通用户 | `player_lin` | `123456` |

---

## 目录结构

```
game-community-platform/
├─ backend/                         Spring Boot 后端
│  └─ src/main/
│     ├─ java/com/gamecommunity/    controller / service / mapper / entity / dto / vo / security
│     └─ resources/
│        ├─ application.yml         配置（数据库、JWT、CORS，均支持环境变量）
│        ├─ schema.sql             建表脚本（14 张表）
│        ├─ data.sql                初始化样例数据
│        └─ static/                 前端构建产物
├─ frontend/                        Vue 3 前端
│  ├─ vite.config.js               开发代理 /api -> 127.0.0.1:8080
│  └─ src/                          api / router / stores / layouts / views / components
└─ image-originals/                 素材原图
```

---

## 数据库设计概览（14 张表）

| 分组 | 表 |
| --- | --- |
| 用户 | `sys_user` |
| 游戏 | `game_category`、`game_info`、`game_rating` |
| 资讯 | `news_category`、`news_info` |
| 社区 | `post_section`、`guide_info`、`post_info` |
| 互动 | `content_comment`、`user_like`、`user_favorite` |
| 运营 | `audit_record`、`banner_info` |

设计要点：
- 资讯/攻略/帖子共用评论、点赞、收藏，通过 `target_type + target_id` 多态关联
- 评论两级结构：`parent_id` 指向根评论，`reply_user_id` 记录被回复人
- 攻略/帖子状态：`0 待审核 / 1 已发布 / 2 已驳回 / 3 已下架`
- 点赞、收藏、评分均有唯一索引，避免重复
- 内容表冗余浏览/点赞/收藏/评论计数，避免列表页聚合查询

---

## 接口约定

- 统一响应：`{ "code": 200, "message": "操作成功", "data": {...} }`
- 鉴权头：`Authorization: Bearer <token>`
- 主要接口前缀：`/api/auth`、`/api/home`、`/api/games`、`/api/news`、`/api/guides`、`/api/posts`、`/api/admin/**`

---

## 说明

- 本项目为本科毕业设计，仅供学习与交流，未经许可请勿用于商业用途
- 游戏封面为通用题材的原创/AI 生成插画，不使用真实游戏商标与受版权保护的角色形象
- 数据库密码、JWT 密钥通过环境变量注入，仓库内不含真实凭据
