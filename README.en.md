# Sky Take-Out

[中文](README.md) · **English**

[![License: MIT](https://img.shields.io/badge/license-MIT-green?style=flat-square)](LICENSE)
![Java](https://img.shields.io/badge/Java-Spring%20Boot%202.7.3-ED8B00?style=flat-square)
![MyBatis](https://img.shields.io/badge/MyBatis-Spring%20Boot%202.2.0-000000?style=flat-square)
![MySQL](https://img.shields.io/badge/MySQL-Druid-4479A1?style=flat-square)
![Redis](https://img.shields.io/badge/Redis-Cache-DC382D?style=flat-square)

A Spring Boot backend for a food delivery system covering both an admin console (employees, categories, dishes, set meals, orders, and reporting) and a mini-program user API (WeChat login, shopping cart, address book, ordering, and payment).

> **Note:** This is a personal Java backend learning project (following the Heima *Sky Take-Out* curriculum architecture), built to practice Spring Boot, MyBatis, Redis caching, JWT authentication, AOP auto-fill, and third-party API integration.

---

## Module Structure

```text
.
├─ sky-common/   # Constants, exceptions, utilities (JWT / OSS / WeChat Pay / HttpClient), and property bindings
├─ sky-pojo/     # Entities, DTOs, and VOs
├─ sky-server/   # Controllers, services, mappers, interceptors, AOP aspects, scheduled tasks, and WebSocket
├─ pom.xml       # Maven multi-module parent (Spring Boot 2.7.3)
└─ LICENSE       # MIT License
```

---

## Tech Stack

| Layer | Libraries | Version (`pom.xml`) |
|---|---|---|
| Core | Spring Boot | `2.7.3` |
| Persistence | MyBatis Spring Boot Starter / PageHelper / Druid | `2.2.0` / `1.3.0` / `1.2.1` |
| Caching | Redis (Spring Data Redis) | Managed by parent |
| Auth & API Docs | JJWT / Knife4j (Swagger) | `0.9.1` / `3.0.2` |
| Files & Export | Aliyun OSS SDK / Apache POI | `3.10.2` / `3.16` |
| Integrations | WeChat Login & Pay APIv3 / Baidu Maps | `wechatpay-apache-httpclient 0.4.8` |
| Utilities | Lombok / FastJSON / AspectJ | `1.18.46` / `1.2.76` / `1.9.4` |

---

## Key Features

- **Admin Backend**: Employee authentication via JWT, dish/set-meal/category management, order processing, operational metrics, and Excel report export (Apache POI).
- **User API**: WeChat login, cached menu browsing (Redis), shopping cart, address management, order submission and lifecycle tracking.
- **Backend Patterns**: Unified API responses and global exception handling, AOP audit-field auto-fill, Aliyun OSS uploads, and Knife4j OpenAPI documentation.

---

## Quick Start

Prerequisites: JDK, Maven, MySQL, and Redis.

1. **Configure Credentials**

   Refer to [`sky-server/src/main/resources/application-dev.yml.example`](sky-server/src/main/resources/application-dev.yml.example) and supply MySQL, Redis, Aliyun OSS, WeChat, and Baidu Map settings via environment variables or local config (**never commit real secrets**).

2. **Build & Run**

```bash
mvn clean package -DskipTests
java -jar sky-server/target/sky-server-1.0-SNAPSHOT.jar
```

Default port: `http://localhost:8080`. Knife4j API docs: `http://localhost:8080/doc.html`.

---

## License

Released under the [MIT License](LICENSE).
