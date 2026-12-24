# 苍穹外卖（Sky Take-Out）

**中文** · [English](README.en.md)

[![License: MIT](https://img.shields.io/badge/license-MIT-green?style=flat-square)](LICENSE)
![Java](https://img.shields.io/badge/Java-Spring%20Boot%202.7.3-ED8B00?style=flat-square)
![MyBatis](https://img.shields.io/badge/MyBatis-Spring%20Boot%202.2.0-000000?style=flat-square)
![MySQL](https://img.shields.io/badge/MySQL-Druid-4479A1?style=flat-square)
![Redis](https://img.shields.io/badge/Redis-Cache-DC382D?style=flat-square)

基于 Spring Boot 的餐饮外卖后端系统，涵盖管理端（员工、分类、菜品、套餐、订单与数据报表）与小程序用户端（微信登录、购物车、地址簿与下单支付）的常见后端业务流程。

> 本仓库为个人 Java 后端学习项目（参考黑马程序员《苍穹外卖》课程架构实现），主要用于练习 Spring Boot、MyBatis、Redis 缓存、JWT 鉴权、AOP 自动填充与第三方服务集成。

---

## 模块结构

```text
.
├─ sky-common/   # 通用常量、异常、工具类（JWT / OSS / WeChat Pay / HttpClient）与配置属性
├─ sky-pojo/     # 实体类（Entity）、数据传输对象（DTO）与视图对象（VO）
├─ sky-server/   # 核心服务：Controller / Service / Mapper、拦截器、AOP 切面、定时任务与 WebSocket
├─ pom.xml       # Maven 多模块父工程（Spring Boot 2.7.3）
└─ LICENSE       # MIT License
```

---

## 技术栈

| 类别 | 组件 | 版本（来自 `pom.xml`） |
|---|---|---|
| 核心框架 | Spring Boot | `2.7.3` |
| 持久层 | MyBatis Spring Boot Starter / PageHelper / Druid | `2.2.0` / `1.3.0` / `1.2.1` |
| 缓存 | Redis（Spring Data Redis） | 跟随父工程 |
| 鉴权与文档 | JJWT / Knife4j（Swagger） | `0.9.1` / `3.0.2` |
| 文件与报表 | Aliyun OSS SDK / Apache POI | `3.10.2` / `3.16` |
| 第三方集成 | 微信登录与微信支付 APIv3 / 百度地图 | `wechatpay-apache-httpclient 0.4.8` |
| 其他 | Lombok / FastJSON / AspectJ | `1.18.46` / `1.2.76` / `1.9.4` |

---

## 核心功能

- **管理端**：员工登录与权限拦截（JWT）、菜品/套餐/分类管理、订单接单与派送处理、营业数据统计与 Excel 报表导出（Apache POI）。
- **用户端**：微信登录、商品浏览与 Redis 缓存、购物车、地址簿、下单与订单状态流转、催单通知。
- **工程化实践**：统一返回结果与全局异常处理、AOP 公共字段自动填充（`AutoFill`）、阿里云 OSS 文件上传、Knife4j 接口文档生成。

---

## 本地运行

前置环境：JDK、Maven、MySQL、Redis。

1. **配置环境变量或本地配置文件**

   参考 [`sky-server/src/main/resources/application-dev.yml.example`](sky-server/src/main/resources/application-dev.yml.example)，通过环境变量或本地 `application-dev.yml` 填入 MySQL、Redis、阿里云 OSS、微信小程序与百度地图配置（**切勿提交真实密钥**）。

2. **编译并启动**

```bash
mvn clean package -DskipTests
java -jar sky-server/target/sky-server-1.0-SNAPSHOT.jar
```

服务默认监听 `http://localhost:8080`，接口文档地址为 `http://localhost:8080/doc.html`。

---

## 协议

本项目基于 [MIT License](LICENSE) 发布。
