# 目录

- [A.技术](#a技术)
  - [1)用户层](#1用户层)
  - [2)网关层](#2网关层)
  - [3)应用层](#3应用层)
  - [4)数据层](#4数据层)
  - [5)工具](#5工具)
- [B.项目结构与分层](#b项目结构与分层)
  - [1)Maven 模块划分](#1maven-模块划分)
    - [sky-common 包职责](#sky-common-包职责)
    - [sky-pojo 三类对象](#sky-pojo-三类对象)
  - [2)分层调用关系](#2分层调用关系)
  - [3)Web 层关键机制](#3web-层关键机制)
  - [4)启动与配置](#4启动与配置)
- [C.业务功能模块说明](#c业务功能模块说明)
  - [1)模块总览](#1模块总览)
  - [2)员工管理](#2员工管理)
  - [3)分类管理](#3分类管理)
  - [4)菜品管理](#4菜品管理)
  - [5)套餐管理](#5套餐管理)
  - [6)店铺营业状态](#6店铺营业状态)
  - [7)用户端 - 微信登录](#7用户端---微信登录)
  - [8)购物车与地址簿](#8购物车与地址簿)
  - [9)用户端 - 订单](#9用户端---订单)
  - [10)管理端 - 订单管理](#10管理端---订单管理)
  - [11)数据统计（已开发）](#11数据统计已开发)
    - [附：导出运营数据报表](#附导出运营数据报表)
  - [12)工作台（已开发）](#12工作台已开发)
- [D.接口清单](#d接口清单)
  - [1)管理端接口（/admin）](#1管理端接口admin)
    - [员工管理 `/admin/employee`](#员工管理-adminemployee)
    - [分类管理 `/admin/category`](#分类管理-admincategory)
    - [菜品管理 `/admin/dish`](#菜品管理-admindish)
    - [套餐管理 `/admin/setmeal`](#套餐管理-adminsetmeal)
    - [店铺与通用 `/admin/shop`、`/admin/common`](#店铺与通用-adminshopadmincommon)
    - [订单管理 `/admin/order`](#订单管理-adminorder)
    - [数据统计 `/admin/report`（已开发）](#数据统计-adminreport已开发)
    - [工作台 `/admin/workspace`（已开发）](#工作台-adminworkspace已开发)
  - [2)用户端接口（/user）](#2用户端接口user)
    - [登录与店铺 `/user/user`、`/user/shop`](#登录与店铺-useruserusershop)
    - [浏览 `/user/category`、`/user/dish`、`/user/setmeal`](#浏览-usercategoryuserdishusersetmeal)
    - [购物车 `/user/shoppingCart`](#购物车-usershoppingcart)
    - [地址簿 `/user/addressBook`](#地址簿-useraddressbook)
    - [订单 `/user/order`](#订单-userorder)
- [E.关键实现细节](#e关键实现细节)
  - [1)JWT 令牌与登录上下文](#1jwt-令牌与登录上下文)
  - [2)公共字段自动填充（AOP + 反射）](#2公共字段自动填充aop-反射)
  - [3)Redis 缓存](#3redis-缓存)
  - [4)WebSocket 来单提醒与催单](#4websocket-来单提醒与催单)
  - [5)定时任务（Spring Task）](#5定时任务spring-task)
  - [6)第三方能力](#6第三方能力)
  - [7)数据统计的 SQL 写法](#7数据统计的-sql-写法)
  - [8)事务与并发](#8事务与并发)
- [F.Redis 详解](#fredis-详解)
  - [1)在本项目里 Redis 承担什么](#1在本项目里-redis-承担什么)
  - [2)依赖、连接与配置](#2依赖连接与配置)
  - [3)RedisConfiguration：为什么必须自定义 RedisTemplate](#3redisconfiguration为什么必须自定义-redistemplate)
  - [4)三处用法的代码](#4三处用法的代码)
  - [5)两种缓存写法对比](#5两种缓存写法对比)
  - [6)缓存相关的问题与现状](#6缓存相关的问题与现状)
  - [7)Redis 的其他常见用途（本项目未用，供了解）](#7redis-的其他常见用途本项目未用供了解)
- [G.Nginx 详解](#gnginx-详解)
  - [1)在本项目里 Nginx 承担什么](#1在本项目里-nginx-承担什么)
  - [2)配置文件的层级结构](#2配置文件的层级结构)
  - [3)本项目 nginx.conf 逐段解读](#3本项目-nginxconf-逐段解读)
  - [4)关键点与常见坑](#4关键点与常见坑)
  - [5)常用运维命令与请求链路](#5常用运维命令与请求链路)
- [H.常用注解说明](#h常用注解说明)
  - [1)Spring / Spring Boot 核心注解](#1spring-spring-boot-核心注解)
  - [2)Web 层注解](#2web-层注解)
  - [3)持久层注解（MyBatis）](#3持久层注解mybatis)
  - [4)Lombok 注解](#4lombok-注解)
  - [5)AOP 与自定义注解](#5aop-与自定义注解)
  - [6)任务、WebSocket 与缓存注解](#6任务websocket-与缓存注解)
  - [7)测试与接口文档注解](#7测试与接口文档注解)
  - [8)一眼看懂：一个请求经过的注解链](#8一眼看懂一个请求经过的注解链)
- [I.待办与已知问题](#i待办与已知问题)
  - [1)尚未开发](#1尚未开发)
  - [2)已修复的问题（2026-09-18）](#2已修复的问题2026-09-18)
  - [3)仍待处理](#3仍待处理)
  - [4)代码规范层面的建议](#4代码规范层面的建议)
- [J.完结](#j完结)
  - [后端代码开发完毕](#后端代码开发完毕)
  - [完成范围](#完成范围)
  - [技术栈回顾](#技术栈回顾)
  - [部署链路](#部署链路)
  - [后续可做（非阻塞项）](#后续可做非阻塞项)

---

# A.技术

## 1)用户层

H5、Vue.js、ElementUI、apache echarts(展示图表)

## 2)网关层

Nginx(http服务器),作用:负载均衡、反向代理、缓存、压缩等
（详见 G 节：本项目 nginx.conf 的静态资源、反向代理、upstream 负载均衡、WebSocket 代理配置逐段说明）

## 3)应用层

* SpringBoot：快速构建Spring项目, 采用 "约定优于配置" 的思想, 简化Spring项目的配置开发。

* SpringMVC：SpringMVC是spring框架的一个模块，springmvc和spring无需通过中间整合层进行整合，可以无缝集成。

* Spring Task:  由Spring提供的定时任务框架。

* httpclient:  主要实现了对http请求的发送。

* Spring Cache:  由Spring提供的数据缓存框架

* JWT:  用于对应用程序上的用户进行身份验证的标记。

* 阿里云OSS:  对象存储服务，在项目中主要存储文件，如图片等。

* Swagger： 可以自动的帮助开发人员生成接口文档，并对接口进行测试。

* POI:  封装了对Excel表格的常用操作。

* WebSocket: 一种通信网络协议，使客户端和服务器之间的数据交换更加简单，用于项目的来单、催单功能实现。

## 4)数据层

* MySQL：关系型数据库, 本项目的核心业务数据都会采用MySQL进行存储。

* Redis：基于key-value格式存储的内存数据库, 访问速度快, 经常使用它做缓存。
    * 项目中用于：店铺营业状态(`SHOP_STATUS`)、用户端菜品缓存(`dish_<分类id>`)、用户端套餐缓存(`setmealCache::<分类id>`)，详见 F 节。

* Mybatis：本项目持久层将会使用Mybatis开发。

* pagehelper: 分页插件。

* spring data redis: 简化java代码操作Redis的API。

## 5)工具

* git： 用于版本控制，管理项目的代码变更。
    * 1.创建git仓库
        * 常用命令：
            * git status  # 查看当前仓库的状态（有哪些文件被修改了）
            * git add .  # 将所有修改的文件添加到暂存区（准备提交）
            * git commit -m "提交信息"  # 提交暂存区的文件到本地仓库（记录下提交信息）
            * git push  # 将本地仓库的代码推送到远程仓库
 
    * 2.创建远程仓库，github仓库(https://github.com/WES-TO/sky-take-out)
    * 3.将本地仓库与远程仓库关联
    * 4.将本地仓库的代码推送到远程仓库
        * Commit and Push

* maven： 用于构建和管理项目的工具。

* junit： 用于编写和运行测试用例的框架。

* apifox： 用于测试和管理API的工具。

---

# B.项目结构与分层

## 1)Maven 模块划分

父工程 `sky-take-out`（pom 打包，继承 `spring-boot-starter-parent 2.7.3`），下分三个子模块：

| 模块 | 职责 | 主要内容 |
| --- | --- | --- |
| sky-common | 公共类，被其他模块依赖 | 常量、上下文、枚举、自定义异常、工具类、配置属性类、统一返回结果 |
| sky-pojo | 实体与数据传输对象 | entity、dto、vo |
| sky-server | 业务代码与配置，项目启动模块 | controller、service、mapper、config、interceptor、aspect、task、websocket |

### sky-common 包职责

* `constant`：常量类。`AutoFillConstant`(公共字段 setter 方法名)、`JwtClaimsConstant`(令牌载荷 key)、`MessageConstant`(提示信息)、`PasswordConstant`(默认密码)、`StatusConstant`(启用/禁用)。
* `context`：`BaseContext`，基于 `ThreadLocal` 保存当前登录用户的 id，供业务层取用。
* `enumeration`：`OperationType`(INSERT / UPDATE)，配合自动填充注解使用。
* `exception`：自定义异常体系。`BaseException` 为父类，其余为业务异常（如 `AccountNotFoundException`、`OrderBusinessException`、`DeletionNotAllowedException` 等），统一由全局异常处理器捕获。
* `json`：`JacksonObjectMapper`，统一 Java 对象 ↔ JSON 的日期格式。
* `properties`：`@ConfigurationProperties` 配置属性类（`JwtProperties`、`AliOssProperties`、`WeChatProperties`、`BaiduProperties`、`ShopProperties`）。
* `result`：`Result<T>`、`PageResult<T>`，统一响应结构。
* `utils`：`JwtUtil`(生成/解析令牌)、`AliOssUtil`(文件上传)、`HttpClientUtil`(发送 http 请求)、`WeChatPayUtil`(微信支付)。

### sky-pojo 三类对象

* `entity`：与数据库表一一对应（Employee、Category、Dish、DishFlavor、Setmeal、SetmealDish、Orders、OrderDetail、ShoppingCart、User、AddressBook）。
* `dto`：前端传入参数的封装（`XxxDTO`、`XxxPageQueryDTO`），避免直接用实体接收。
* `vo`：返回给前端展示的对象（`XxxVO`），可按页面需要拼装字段，不直接暴露数据库结构。

## 2)分层调用关系

```
浏览器/H5 端 ──► Nginx ──► Controller(接收参数、封装 Result)
                              │
                              ▼
                          Service(业务逻辑、事务控制、缓存)
                              │
                              ▼
                          Mapper(MyBatis / 注解 SQL)
                              │
                              ▼
                        MySQL、Redis
```

* Controller 只负责参数接收与结果封装，不写业务逻辑。
* Service 层接口与实现分离（`service` / `service/impl`），事务注解 `@Transactional` 加在实现类的写操作方法上。
* Mapper 层简单 SQL 用注解（`@Select`），动态 SQL 写在 `resources/mapper/*.xml`。

## 3)Web 层关键机制

* **双 JWT 拦截器**（`WebMvcConfiguration#addInterceptors`）：
    * `JwtTokenAdminInterceptor` 拦截 `/admin/**`，放行 `/admin/employee/login`；
    * `JwtTokenUserInterceptor` 拦截 `/user/**`，放行 `/user/user/login`、`/user/user/shop`。
    * 校验通过后把 id 存入 `BaseContext`，请求结束由拦截器的 `afterCompletion` 清理。
* **全局异常处理**：`handler/GlobalExceptionHandler`，`@RestControllerAdvice` 捕获业务异常、SQL 异常等并统一返回 `Result.error(...)`。
* **公共字段自动填充**：自定义注解 `@AutoFill` + AOP 切面 `AutoFillAspect`，在 Mapper 方法执行前用反射填充 create_time/create_user/update_time/update_user。
* **消息转换器扩展**：重写 `extendMessageConverters`，把自定义 `JacksonObjectMapper` 放到转换器列表首位，统一日期序列化格式。
* **接口文档**：knife4j 注册 `docket1`(管理端，`com.sky.controller.admin`)、`docket2`(用户端，`com.sky.controller.user`)两个分组，访问 `http://localhost:8080/doc.html`。

## 4)启动与配置

* 启动类：`com.sky.SkyApplication`，注解 `@SpringBootApplication`、`@EnableTransactionManagement`(注解式事务)、`@EnableCaching`(缓存注解)、`@EnableScheduling`(开启定时任务调度)，缺一不可。
* 端口 8080，激活 profile：`dev`（敏感配置写在 `application-dev.yml`）。
* MyBatis：`mapper-locations: classpath:mapper/*.xml`，`type-aliases-package: com.sky.entity`，开启驼峰映射 `map-underscore-to-camel-case: true`。
* 数据源：Druid 连接池；缓存：Spring Data Redis。

---

# C.业务功能模块说明

## 1)模块总览

| 端 | 模块 | 说明 |
| --- | --- | --- |
| 管理端 | 员工管理 | 登录/退出、新增、分页查询、启用禁用、编辑 |
| 管理端 | 分类管理 | 新增、分页查询、删除、修改、启用禁用、按类型查询 |
| 管理端 | 菜品管理 | 新增(含口味)、分页查询、删除、修改、起售停售、按分类查询 |
| 管理端 | 套餐管理 | 新增、分页查询、删除、修改、起售停售、按 id 查询 |
| 管理端 | 店铺管理 | 设置/获取店铺营业状态 |
| 管理端 | 订单管理 | 条件搜索、各状态数量统计、详情、接单、拒单、取消、派送、完成 |
| 管理端 | 数据统计 | 营业额统计、用户统计、订单统计、Top10 菜品销量 |
| 管理端 | 工作台 | 今日运营数据、订单总览、菜品总览、套餐总览 |
| 用户端 | 微信登录 | 小程序登录，首次登录自动注册 |
| 用户端 | 分类/菜品/套餐浏览 | 按分类查询，查询结果走 Redis 缓存 |
| 用户端 | 购物车 | 添加、减少、查看、清空 |
| 用户端 | 地址簿 | 增删改查、设置默认地址 |
| 用户端 | 订单 | 下单、支付、历史订单、详情、取消、再来一单、催单 |

## 2)员工管理

* 登录：`EmployeeServiceImpl#login` 用 MD5 对密码加密后比对，账号不存在/密码错误/被锁定分别抛出不同异常；登录成功用 `JwtUtil` 生成令牌返回。
* 新增员工：未设置初始密码时使用常量中的默认密码 `123456`，用户名重复由数据库唯一索引兜底，异常由全局异常处理器转成友好提示。
* 公共字段（创建/修改人、时间）由 AOP 自动填充，Controller、Service 无需关心。
* 分页查询使用 PageHelper：`PageHelper.startPage(...)` 后紧接查询，结果封装成 `PageResult`。

## 3)分类管理

* 分类与菜品/套餐存在关联：删除前先按 `categoryId` 统计关联的菜品、套餐数量，存在关联时抛 `DeletionNotAllowedException` 提示"当前分类关联了菜品/套餐，不能删除"。
* 分类的启用禁用同时影响用户端可见性（用户端查询条件里限定 status = 1）。
* 修改分类后需清理用户端菜品缓存，保证数据一致。

## 4)菜品管理

* 新增菜品：同时写入 `dish` 与 `dish_flavor` 两张表（口味数据），方法加 `@Transactional`。
* 修改菜品：先删掉原有口味数据再重新插入，整体同样在事务中。
* 删除菜品：批量删除，先校验是否被套餐关联（`setmeal_dish`），被关联则不允许删除；起售中的菜品也不允许删除。
* 起售停售：停售前需检查是否被起售中的套餐包含。
* **缓存处理**：用户端按分类查询菜品的结果缓存到 Redis，key 形如 `dish_<categoryId>`；新增/修改/删除/起售停售菜品时用 `redisTemplate.keys("dish_*")` 批量清理，避免脏数据。

## 5)套餐管理

* 套餐与菜品是多对多关系（`setmeal_dish`），新增/修改时先删旧关联再写新关联，同样在事务中。
* 停售套餐前会校验包含的菜品是否已停售（`SetmealEnableFailedException`）。
* 选项等固定数据通过常量类维护。

## 6)店铺营业状态

* 管理端 `PUT /admin/shop/{status}` 设置营业状态，用户端 `GET /user/shop/status` 查询。
* 状态存在 Redis（key = `SHOP_STATUS`），读写都走 `redisTemplate.opsForValue()`，避免频繁访问数据库。
* 用户端该接口在拦截器中被放行，未登录也能看到店铺是否营业。

## 7)用户端 - 微信登录

* `UserServiceImpl#wxLogin`：用 code 调用微信接口换取 openid，按 openid 查询用户，不存在则自动注册（新用户也会写入 create_time，因此会体现在数据统计里）。
* 登录成功返回 `UserLoginVO`（id、openid、token），令牌名称为 `authentication`。

## 8)购物车与地址簿

* 购物车按 `userId` 隔离：添加时若已存在同一菜品/套餐则数量 +1，减少数量为 0 时删除记录；下单成功后清空购物车。
* 购物车中菜品会校验起售状态，已停售的菜品不能加入或会提示。
* 地址簿的增删改查都限定当前用户；设置默认地址用 `@Transactional` 先把该用户所有地址置为非默认，再把目标地址置为默认。

## 9)用户端 - 订单

* **下单**：`OrderServiceImpl#submitOrder`，`@Transactional`。流程为：校验地址簿 → 校验购物车非空 → 用百度地图接口计算用户地址与店铺地址的驾车距离，超过最大配送距离（`MAX_DISTANCE = 5000`，5 公里）则抛 `OrderBusinessException` → 构造订单与订单明细 → 清空购物车。初始状态"待付款"、支付状态"未支付"。

    * **订单号生成**：`orders.setNumber(System.currentTimeMillis() + 4位随机数)`，保证唯一（早期版本曾直接用收货手机号 `addressBook.getPhone()` 作订单号，同一手机号多次下单会重复，已修正）。`getByNumber` 中的 `order by id desc limit 1` 保留作兜底，`paymentSuccess` 优先按订单 id 查询。
* **支付**：`paymentSuccess` 本地调试版直接置为已支付 + 待接单，并记录结账时间；重复支付会被幂等处理（已支付直接返回），随后通过 WebSocket 推送"来单提醒"。
* **用户端查询**：历史订单、订单详情都按当前用户 id 过滤；"再来一单"把原订单明细重新加入购物车。
* **取消订单**：校验订单状态，只有待付款/待接单等允许取消的状态才能取消，已完成的订单不允许。
* **催单**：`reminder(id)` 校验订单存在且处于待接单状态，通过 WebSocket 推送给商家端。

## 10)管理端 - 订单管理

* 条件搜索支持订单号、手机号、下单时间区间、订单状态、用户 id 等组合条件，使用 PageHelper 分页。
* 各状态订单数量统计返回 `OrderStatisticsVO`（待接单、待派送、派送中）。
* 接单 / 拒单 / 取消 / 派送 / 完成都是状态流转，每一步都会校验当前状态是否合法；拒单和取消需要记录取消原因与取消时间。
* 订单状态常量集中在 `Orders` 实体：1 待付款、2 待接单、3 已接单、4 派送中、5 已完成、6 已取消。

## 11)数据统计（已开发）

| 接口 | 统计口径 | 返回 VO |
| --- | --- | --- |
| `GET /admin/report/turnoverStatistics` | 每天"已完成"订单的 `amount` 合计，无订单记 0 | `TurnoverReportVO`(dateList、turnoverList) |
| `GET /admin/report/userStatistics` | 每天的用户总数（`create_time <= 当天`）与新增用户数 | `UserReportVO`(dateList、totalUserList、newUserList) |
| `GET /admin/report/ordersStatistics` | 每天的订单总数、有效订单数（已完成），以及区间总订单数、有效订单数、订单完成率 | `OrderReportVO` |
| `GET /admin/report/top10` | 区间内已完成订单的菜品销量 Top10（按 `order_detail.number` 汇总倒序） | `SalesTop10ReportVO`(nameList、numberList) |

实现要点：

* 都是"按天"统计，先由 `begin` 逐天 +1 构造日期集合，再逐天查询，最后用 `StringUtils.join(list, ",")` 拼成逗号分隔字符串返回（前端 echarts 直接用），如 `2026-09-01,2026-09-02`。
* 时间区间统一用 `LocalDateTime.of(date, LocalTime.MIN)` 与 `LocalTime.MAX` 包住一整天。
* 订单维度统计抽出了私有方法 `getOrderCount(begin, end, status)`，status 传 null 表示不限状态。
* 汇总值用 `stream().reduce(Integer::sum).orElse(0)` 求和；订单完成率 = 有效订单数 / 总订单数，分母为 0 时返回 0.0，避免除零。

### 附：导出运营数据报表

* 接口 `GET /admin/report/export`，无入参，固定导出**最近 30 天**（`LocalDate.now().minusDays(30)` 到 `minusDays(1)`，不含当天）。
* 概览数据复用 `WorkspaceService#getBusinessData(begin, end)`，明细数据按天循环写入 30 行。
* 实现方式（`ReportServiceImpl#exportBusinessData`）：
    1. 从 classpath 读取模板 `template/运营数据报表模板.xlsx`（`getResourceAsStream`）；
    2. `new XSSFWorkbook(in)` 基于模板创建 Excel 对象，保留模板的样式与合并单元格；
    3. 按行列坐标 `sheet.getRow(n).getCell(m).setCellValue(...)` 填值；
    4. `response.getOutputStream()` 拿到输出流，`excel.write(out)` 把文件直接写回浏览器，最后依次关闭流。
* 细节：方法返回 `void`，数据直接写进响应体（不是返回 `Result`），所以前端要用 blob 方式下载；后端没有设置 `Content-Disposition`，文件名由前端指定。

## 12)工作台（已开发）

| 接口 | 说明 |
| --- | --- |
| `GET /admin/workspace/businessData` | 今日运营数据：营业额、有效订单数、订单完成率、平均客单价、新增用户数 |
| `GET /admin/workspace/overviewOrders` | 订单总览：待接单、待派送、已完成、已取消、全部订单数量 |
| `GET /admin/workspace/overviewDishes` | 菜品总览：起售数量、停售数量 |
| `GET /admin/workspace/overviewSetmeals` | 套餐总览：起售数量、停售数量 |

实现要点：

* 时间范围为当天：`LocalDateTime.now().with(LocalTime.MIN)` 到 `with(LocalTime.MAX)`。
* 平均客单价 = 营业额 / 有效订单数；订单完成率 = 有效订单数 / 总订单数，两者都在分母非 0 时才计算。
* 总览类查询复用了 `XxxMapper#countByMap`，通过 Map 动态传 status 条件，若查询范围需要不限时间则只传 status。
* 菜品/套餐总览的起售、停售状态取自 `StatusConstant`（1 起售、0 停售）。

---

# D.接口清单

## 1)管理端接口（/admin）

### 员工管理 `/admin/employee`

| 方法 | 路径 | 功能 |
| --- | --- | --- |
| POST | `/login` | 员工登录（返回 id、userName、name、token） |
| POST | `/logout` | 员工退出 |
| POST | `/` | 新增员工 |
| GET | `/page` | 员工分页查询（page、pageSize、name） |
| POST | `/status/{status}` | 启用禁用员工账号 |
| GET | `/{id}` | 根据 id 查询员工 |
| PUT | `/` | 编辑员工信息（含修改密码） |

### 分类管理 `/admin/category`

| 方法 | 路径 | 功能 |
| --- | --- | --- |
| POST | `/` | 新增分类 |
| GET | `/page` | 分类分页查询（name、type、page、pageSize） |
| DELETE | `/` | 删除分类（支持批量，ids） |
| PUT | `/` | 修改分类 |
| POST | `/status/{status}` | 启用禁用分类 |
| GET | `/list` | 根据类型查询分类（type：1 菜品分类 2 套餐分类） |

### 菜品管理 `/admin/dish`

| 方法 | 路径 | 功能 |
| --- | --- | --- |
| POST | `/` | 新增菜品（含口味） |
| GET | `/page` | 菜品分页查询（name、categoryId、status、page、pageSize） |
| DELETE | `/` | 批量删除菜品（ids） |
| GET | `/{id}` | 根据 id 查询菜品（含口味） |
| PUT | `/` | 修改菜品 |
| GET | `/list` | 根据分类 id 查询菜品 |
| POST | `/status/{status}` | 菜品起售 / 停售 |

### 套餐管理 `/admin/setmeal`

| 方法 | 路径 | 功能 |
| --- | --- | --- |
| POST | `/` | 新增套餐 |
| GET | `/page` | 套餐分页查询（name、categoryId、status、page、pageSize） |
| DELETE | `/` | 批量删除套餐（ids） |
| POST | `/status/{status}` | 套餐起售 / 停售 |
| GET | `/{id}` | 根据 id 查询套餐 |
| PUT | `/` | 修改套餐 |

### 店铺与通用 `/admin/shop`、`/admin/common`

| 方法 | 路径 | 功能 |
| --- | --- | --- |
| PUT | `/admin/shop/{status}` | 设置店铺营业状态 |
| GET | `/admin/shop/status` | 获取店铺营业状态 |
| POST | `/admin/common/upload` | 文件上传（走阿里云 OSS，返回图片访问地址） |

### 订单管理 `/admin/order`

| 方法 | 路径 | 功能 |
| --- | --- | --- |
| GET | `/conditionSearch` | 订单条件搜索（订单号、手机号、时间区间、状态等） |
| GET | `/statistics` | 各个状态订单数量统计 |
| GET | `/details/{id}` | 查询订单详情 |
| PUT | `/confirm` | 接单 |
| PUT | `/rejection` | 拒单（需填拒单原因） |
| PUT | `/cancel` | 取消订单（需填取消原因） |
| PUT | `/delivery/{id}` | 派送订单 |
| PUT | `/complete/{id}` | 完成订单 |

### 数据统计 `/admin/report`（已开发）

| 方法 | 路径 | 功能 |
| --- | --- | --- |
| GET | `/turnoverStatistics` | 营业额统计（begin、end） |
| GET | `/userStatistics` | 用户统计（begin、end） |
| GET | `/ordersStatistics` | 订单统计（begin、end） |
| GET | `/top10` | Top10 菜品销量统计（begin、end） |
| GET | `/export` | 导出运营数据报表（Excel，固定统计最近 30 天，无入参） |

### 工作台 `/admin/workspace`（已开发）

| 方法 | 路径 | 功能 |
| --- | --- | --- |
| GET | `/businessData` | 今日运营数据 |
| GET | `/overviewOrders` | 订单管理数据总览 |
| GET | `/overviewDishes` | 菜品总览 |
| GET | `/overviewSetmeals` | 套餐总览 |

## 2)用户端接口（/user）

### 登录与店铺 `/user/user`、`/user/shop`

| 方法 | 路径 | 功能 |
| --- | --- | --- |
| POST | `/user/user/login` | 微信登录（code） |
| GET | `/user/shop/status` | 获取店铺营业状态（免登录） |

### 浏览 `/user/category`、`/user/dish`、`/user/setmeal`

| 方法 | 路径 | 功能 |
| --- | --- | --- |
| GET | `/user/category/list` | 查询分类（按 type） |
| GET | `/user/dish/list` | 根据分类 id 查询菜品（走 Redis 缓存） |
| GET | `/user/setmeal/list` | 根据分类 id 查询套餐 |
| GET | `/user/setmeal/dish/{id}` | 根据套餐 id 查询包含的菜品列表 |

### 购物车 `/user/shoppingCart`

| 方法 | 路径 | 功能 |
| --- | --- | --- |
| POST | `/add` | 添加购物车（菜品/套餐，数量 +1） |
| POST | `/sub` | 减少购物车中的商品数量 |
| GET | `/list` | 查看购物车 |
| DELETE | `/clean` | 清空购物车 |

### 地址簿 `/user/addressBook`

| 方法 | 路径 | 功能 |
| --- | --- | --- |
| GET | `/list` | 查询当前用户的所有地址 |
| POST | `/` | 新增地址 |
| GET | `/{id}` | 根据 id 查询地址 |
| PUT | `/` | 根据 id 修改地址 |
| PUT | `/default` | 设置默认地址 |
| DELETE | `/` | 根据 id 删除地址 |
| GET | `/default` | 查询默认地址 |

### 订单 `/user/order`

| 方法 | 路径 | 功能 |
| --- | --- | --- |
| POST | `/submit` | 用户下单 |
| GET | `/historyOrders` | 用户查询历史订单（page、pageSize、status） |
| GET | `/orderDetail/{id}` | 用户查询订单详情 |
| PUT | `/cancel/{id}` | 取消订单 |
| POST | `/repetition/{id}` | 再来一单 |
| PUT | `/payment` | 订单支付 |
| GET | `/reminder/{id}` | 催单 |

---

# E.关键实现细节

## 1)JWT 令牌与登录上下文

* `JwtUtil` 基于 jjwt 实现，管理端密钥 `itcast`、用户端密钥 `itheima`，有效期均为 7200000 ms（2 小时）；令牌名称分别为 `token` 和 `authentication`。
* 拦截器从请求头取出令牌 → 解析 → 把 id 放入 `BaseContext`（ThreadLocal）→ 业务层通过 `BaseContext.getCurrentId()` 获取当前操作人。
* 由于 ThreadLocal 与线程绑定，拦截器必须在 `afterCompletion` 中调用 `BaseContext.removeCurrentId()`，否则线程池复用会导致用户身份串号。

## 2)公共字段自动填充（AOP + 反射）

* 自定义注解 `@AutoFill(OperationType.INSERT / UPDATE)`，标在 Mapper 的 insert/update 方法上。
* 切面 `AutoFillAspect` 的切入点：

```java
@Pointcut("execution(* com.sky.mapper.*.*(..)) && @annotation(com.sky.annotation.AutoFill)")
```

* `@Before` 前置通知中取方法参数第一个实体对象，INSERT 时填充 create_time、create_user、update_time、update_user 四个字段，UPDATE 只填充后两个；字段名常量集中在 `AutoFillConstant`，用 `getDeclaredMethod` + `invoke` 反射赋值。

## 3)Redis 缓存

| 缓存内容 | key | 读 | 写/清理 |
| --- | --- | --- | --- |
| 用户端菜品列表 | `dish_<categoryId>` | 用户端菜品查询先查缓存，命中直接返回 | 未命中查库并写入；菜品增删改、起售停售时 `redisTemplate.keys("dish_*")` 后批量 delete |
| 用户端套餐列表 | Spring Cache 自动生成：`setmealCache::<categoryId>` | 用户端套餐查询由 `@Cacheable` 自动完成，命中不执行方法体 | 管理端套餐新增/修改/删除/起售停售用 `@CacheEvict`（改单个分类按 key 清，其余 `allEntries = true` 清空） |
| 店铺营业状态 | `SHOP_STATUS` | 用户端/管理端读取 | 管理端设置营业状态时写入 |

* 项目里用了**两套缓存写法**，注意区分：
    * **菜品**是手写式——注入 `RedisTemplate`，key 前缀 `dish_`，失效时 `keys("dish_*")` 批量删除，粒度粗但直观；
    * **套餐**是注解式——`@Cacheable` / `@CacheEvict`，key 由 Spring Cache 按 `cacheNames::参数` 生成，需要启动类开 `@EnableCaching`，且缓存对象必须实现 `Serializable`（`SetmealVO` 已实现）。

* `RedisConfiguration` 中自定义 `RedisTemplate`，key 使用 `StringRedisSerializer`（否则默认 JDK 序列化，redis 里会看到乱码 key）。
* 缓存清理采用"全部菜品缓存清空"的粗粒度方案，实现简单且能保证一致性，代价是并发写时命中率下降。

## 4)WebSocket 来单提醒与催单

* 服务端端点：`@ServerEndpoint("/ws/{sid}")`，会话保存在 `ConcurrentHashMap<String, Session>` 中（群发时可能同时有连接建立/断开，用 HashMap 会抛 `ConcurrentModificationException`）。
* `onOpen` 建立连接时把 sid → session 存入 map，`onClose` 移除，`sendToAllClient` 遍历所有会话群发消息。
* 消息体是与前端约定的 JSON：

```json
{ "type": 1, "orderId": 12, "content": "订单号:202609181234" }
```

    * `type = 1`：来单提醒，在支付成功后推送（前端播放 `preview.mp3` 并弹出"待接单"通知）；
    * `type = 2`：客户催单，用户调用催单接口时推送。
* 注意 `WebSocketServer` 是单例 Bean，而每一次 WebSocket 连接都会创建新实例，因此会话 map 必须声明为 `static` 才能被所有连接共享。

## 5)定时任务（Spring Task）

| 类 | cron | 作用 |
| --- | --- | --- |
| `OrderTask#processTimeoutOrder` | `0 * * * * ?`（每分钟） | 把下单超过 15 分钟仍处于"待付款"的订单置为"已取消"，取消原因"订单超时,自动取消" |
| `OrderTask#processDeliveryOrder` | `0 0 1 * * ?`（每天凌晨 1 点） | 把派送中超过 60 分钟的订单置为"已完成"（处理用户忘记点确认的情况） |
| `WebSocketTask#sendMessageToClient` | `0/5 * * * * ?`（每 5 秒） | 演示/联调用，通过 WebSocket 群发服务端当前时间 |
| `MyTask#executeTask` | 已注释 | 定时任务入门示例，未启用 |

## 6)第三方能力

* **阿里云 OSS**：`AliOssUtil` 封装 `OSSClient`，文件上传接口接收 `MultipartFile`，用 UUID 生成文件名后上传，返回公网访问地址。
* **百度地图**：`BaiduMapService` 调用驾车路线规划接口计算用户收货地址与店铺地址的距离，超出配送范围时拒绝下单。
* **微信登录**：`HttpClientUtil` 调用微信 `jscode2session` 接口，用 code 换取 openid。
* **微信支付**：`WeChatPayUtil` 已封装，当前 `paymentSuccess` 为本地调试版本（直接置为支付成功），真实支付流程未接入。
* **POI 报表导出**：`exportBusinessData` 以 `template/运营数据报表模板.xlsx` 为模板创建 `XSSFWorkbook`，往指定单元格填值后直接写进 `HttpServletResponse` 的输出流，实现"点击即下载"。模板方式的好处是表头、样式、合并单元格全在 Excel 里做好，代码只需关心坐标和数据。

## 7)数据统计的 SQL 写法

动态条件统计用 Map 传参 + `<where>` + `<if>`，抽成 `sumByMap` / `countByMap` 两个通用方法，营业额、订单数、用户数都复用它们：

```xml
<select id="sumByMap" resultType="java.lang.Double">
    select sum(amount) from orders
    <where>
        <if test="begin != null"> and order_time &gt;= #{begin} </if>
        <if test="end != null"> and order_time &lt;= #{end} </if>
        <if test="status != null"> and status = #{status} </if>
    </where>
</select>
```

Top10 销量是订单明细表与订单表的关联 + 分组 + 排序 + 截断，一次查询完成：

```xml
<select id="getTop10Sales" resultType="com.sky.dto.GoodsSalesDTO">
    select od.name, sum(od.number) number from order_detail od, orders o
    where od.order_id = o.id and o.status = 5
    <if test="begin != null"> and o.order_time &gt;= #{begin} </if>
    <if test="end != null"> and o.order_time &lt;= #{end} </if>
    group by od.name
    order by number desc
    limit 0,10
</select>
```

* 注意 XML 中 `<`、`<=` 需转义为 `&lt;`、`&lt;=`，否则会被当成标签解析报错。
* 逗号拼接的字符串便于前端 echarts 直接作为类目轴/数值轴使用，但前端需要自行按 `,` 拆分。

## 8)事务与并发

* 涉及多表写的操作（新增/修改菜品与口味、套餐与菜品关联、下单、设置默认地址等）都加 `@Transactional`。
* 当前项目**未引入 Redisson / 分布式锁**，缓存更新采用"先改库、再清缓存"的方式；单机部署下可接受，集群部署时存在缓存与库不一致的窗口期。

---

---

---

# F.Redis 详解

## 1)在本项目里 Redis 承担什么

| 用途 | key | 数据类型 | 说明 |
| --- | --- | --- | --- |
| 店铺营业状态 | `SHOP_STATUS` | String（存整数 1/0） | 管理端写、用户端读的开关量，读多写极少 |
| 用户端菜品列表 | `dish_<categoryId>` | String（JDK 序列化的 List） | 手写 `RedisTemplate` 缓存 |
| 用户端套餐列表 | `setmealCache::<categoryId>` | String（JDK 序列化的 Result） | Spring Cache 注解式缓存 |

共同点：都是**读多写少**的数据。菜品/套餐的增删改、营业状态切换是低频操作，而用户端每次进首页都要查一遍，放 Redis 就是为了避免这些查询直接压到 MySQL。

## 2)依赖、连接与配置

* 依赖（`sky-server/pom.xml`）：
    * `spring-boot-starter-data-redis`：客户端默认 **Lettuce**（基于 Netty，线程安全、支持异步，比老版 Jedis 更适合多线程共享连接）；
    * `spring-boot-starter-cache`：提供 `@Cacheable`、`@CacheEvict` 等注解支持。
* 连接配置（`application.yml` 读占位符，真实值在 `application-dev.yml`）：

```yaml
spring:
  redis:
    host: ${sky.redis.host}          # dev: localhost
    port: ${sky.redis.port}          # dev: 6379
    database: ${sky.redis.database}  # dev: 10
```

* **注意 `database: 10`**：Redis 默认有 16 个逻辑库（0~15），本项目用的是 **10 号库**。用 Another Redis Desktop Manager 等工具连上去默认看的是 db0，会以为"缓存没生效"，记得切到 db10。
* 命令行查看（`-n 10` 指定库号）：

```bash
redis-cli -n 10 keys "dish_*"         # 查看菜品缓存 key（生产环境慎用 keys）
redis-cli -n 10 get SHOP_STATUS       # 查看店铺营业状态
redis-cli -n 10 ttl setmealCache::12  # 看套餐缓存过期时间，-1 表示永不过期
redis-cli -n 10 dbsize                # 当前库 key 数量
```

## 3)RedisConfiguration：为什么必须自定义 RedisTemplate

Spring Boot 自动配置的 `RedisTemplate` 默认使用 **JDK 序列化**，连 key 都会被写成带乱码前缀的二进制（`redis-cli` 里看到的是 `\xac\xed\x00\x05t\x00\x0cSHOP_STATUS` 这种东西，完全没法排查）。所以项目里自定义了一个：

```java
@Configuration
public class RedisConfiguration {
    @Bean
    public RedisTemplate redisTemplate(RedisConnectionFactory redisConnectionFactory) {
        RedisTemplate redisTemplate = new RedisTemplate();
        redisTemplate.setConnectionFactory(redisConnectionFactory);   // 连接工厂由 Boot 自动配置
        redisTemplate.setKeySerializer(new StringRedisSerializer());  // 关键：key 用字符串序列化
        return redisTemplate;
    }
}
```

* **key 用 `StringRedisSerializer`** → Redis 里看到的就是可读的 `SHOP_STATUS`、`dish_1`。
* **value 没改，仍是默认的 `JdkSerializationRedisSerializer`**，由此带来三个后果：
    * 存入的对象必须实现 `Serializable`，否则运行时报 `NotSerializableException`（`Result`、`DishVO`、`Setmeal`、`SetmealVO` 都已实现）；
    * 用 `redis-cli get` 看到的是乱码，属正常现象，不代表存坏了；
    * 想要可读的 JSON，可以换成 `GenericJackson2JsonRedisSerializer`（本项目未用）。
* 因为自己定义了名为 `redisTemplate` 的 Bean，Boot 自动配置的那个会退让，全项目统一走这一个。

## 4)三处用法的代码

**① 店铺营业状态（`ShopController`，管理端写、用户端读）**

```java
public static final String KEY = "SHOP_STATUS";

@PutMapping("/{status}")                        // 管理端设置营业状态
public Result setStatus(@PathVariable Integer status){
    redisTemplate.opsForValue().set(KEY, status);
    return Result.success();
}
```

* `opsForValue()` 表示操作 String 类型的 value，整数值直接存。
* 没有设置过期时间：营业状态是长期状态，应用重启后还要保留 —— 这正是用 Redis 而不是 JVM 静态变量的原因，多实例之间也能共享同一份状态。

**② 菜品缓存（`com.sky.controller.user.DishController`，手写式）**

```java
String key = "dish_" + categoryId;                                        // 1. 拼 key
List<DishVO> list = (List<DishVO>) redisTemplate.opsForValue().get(key);  // 2. 先查缓存
if (list != null && !list.isEmpty()) {
    return Result.success(list);                                          // 3. 命中直接返回
}
list = dishService.listWithFlavor(dish);                                  // 4. 未命中查库
redisTemplate.opsForValue().set(key, list);                               // 5. 回写缓存
```

    这就是标准的 **Cache Aside（旁路缓存）** 模式：读的时候"先查缓存、未命中查库再回写"。
    失效侧在管理端 `DishController`：新增/修改/删除/起售停售菜品后，用 `redisTemplate.keys("dish_*")` 拿到全部菜品 key 再批量 `delete`。

**③ 套餐缓存（`com.sky.controller.user.SetmealController`，注解式）**

```java
@Cacheable(cacheNames = "setmealCache", key = "#categoryId")   // 读：命中则不执行方法体
public Result<List<Setmeal>> list(Long categoryId) { ... }

// 管理端 SetmealController
@CacheEvict(cacheNames = "setmealCache", key = "#setmealDTO.categoryId")  // 改单个分类，精确清
@CacheEvict(cacheNames = "setmealCache", allEntries = true)               // 新增/删除/批量改，全清
```

## 5)两种缓存写法对比

| 维度 | 手写 RedisTemplate（菜品、营业状态） | Spring Cache 注解（套餐） |
| --- | --- | --- |
| key 生成 | 自己拼字符串 `dish_1` | 框架按 `cacheNames::参数` 生成 `setmealCache::1` |
| 序列化 | 受自定义 `RedisTemplate` 影响 | 由 `RedisCacheManager` 决定（key 字符串、value JDK） |
| 失效 | 自己调 `delete`，通常整片清 | `@CacheEvict` 按 key 清或 `allEntries` 全清 |
| 代码量 | 多，每个方法都要写查缓存/回写 | 少，一个注解搞定 |
| 可控性 | 高，可加过期时间、可写复杂判断 | 低，但足够应付常规场景 |

> 一个常见坑：`@Cacheable` 靠**代理**生效，同一个类里 A 方法直接调 B 方法不会走缓存。本项目注解都加在 Controller 上、由容器调用，所以没有这个问题。

## 6)缓存相关的问题与现状

* **过期时间**：Spring Boot 的 `RedisCacheManager` 默认**不给缓存设 TTL**（永不过期），项目里也没有自定义 `RedisCacheConfiguration`，所以 `setmealCache::*` 只能靠 `@CacheEvict` 清；`dish_*` 同样没有过期时间。建议加一个兜底 TTL（如 30 分钟），防止漏清造成长期脏数据。
* **一致性**：采用"先改库、再清缓存"，单机下没问题；集群并发下存在"清完缓存又被旧数据回写"的窗口，可用延迟双删或订阅 binlog 解决。
* **缓存穿透 / 击穿 / 雪崩**：本项目均未处理（没有空值缓存、没有互斥锁或逻辑过期、没给 key 加随机过期时间）。数据量小暂时不受影响，但这是高频考点。
* **`keys` 命令**：`redisTemplate.keys("dish_*")` 底层是 Redis 的 `KEYS`，会**全库扫描并阻塞单线程的 Redis**。本项目 key 数量可控所以可接受，生产环境应改用 `SCAN` 或用一个 Set 记录待清理的 key。

## 7)Redis 的其他常见用途（本项目未用，供了解）

* **分布式锁**（`SETNX` + 过期时间，或用 Redisson）—— 可解决定时任务在多实例下重复执行的问题；
* **登录凭证 / 验证码存储**—— 本项目 JWT 是无状态的、没存 Redis，因此**退出登录只能前端删令牌，服务端无法主动让令牌失效**；
* 计数器、排行榜（ZSet）、简单消息队列（List / Stream）。

---

# G.Nginx 详解

## 1)在本项目里 Nginx 承担什么

| 角色 | 对应配置 | 作用 |
| --- | --- | --- |
| 静态资源服务器 | `location / { root html/sky; }` | 部署管理端 Vue 打包产物（`html/sky`），浏览器直接取 html/css/js |
| 反向代理 | `location /api/`、`location /user/` | 把前端请求转发给后端 `127.0.0.1:8080`，对前端隐藏后端真实地址 |
| 负载均衡 | `upstream webservers` + `weight` | 后端多实例时按权重分流 |
| WebSocket 代理 | `location /ws/` | 转发长连接，支撑来单提醒 / 催单 |

一句话：**前端只认 `http://localhost`（80 端口），请求先到 Nginx，由它决定哪些直接返回文件、哪些转给后端。**

## 2)配置文件的层级结构

```
nginx.conf
├── 全局块          worker_processes 1;                  # 工作进程数
├── events 块       worker_connections 1024;             # 单进程最大连接数
└── http 块
    ├── map $http_upgrade $connection_upgrade            # WebSocket 变量映射
    ├── upstream webservers { server 127.0.0.1:8080; }   # 后端服务器组
    └── server 块                                        # 一个虚拟主机
        ├── listen 80; server_name localhost;
        └── location 块                                  # 按 URI 前缀匹配，决定怎么处理
```

* Nginx 是 **master + worker** 多进程模型：master 读配置、管进程，worker 处理请求，所以改完配置可以 `nginx -s reload` 平滑生效、不中断已有连接。
* `worker_processes 1 × worker_connections 1024` ≈ 理论上限 1024 个连接，学习环境足够。

## 3)本项目 nginx.conf 逐段解读

**① WebSocket 需要的变量映射**

```nginx
map $http_upgrade $connection_upgrade {
    default upgrade;
    ''      close;
}
```

    请求头 `Upgrade` 有值时（WebSocket 握手），`$connection_upgrade` 取 `upgrade`；普通 HTTP 请求（`Upgrade` 为空）取 `close`。有了它，后面同一个 `proxy_set_header Connection` 才能同时兼容两种请求。

**② 后端服务器组（负载均衡）**

```nginx
upstream webservers {
    server 127.0.0.1:8080 weight=90;
    #server 127.0.0.1:8088 weight=10;
}
```

    * `upstream` 定义一个后端池，`proxy_pass http://webservers/...` 就是请求这个池。
    * `weight` 是权重，默认策略为**轮询**：把 8088 那行取消注释后，大约每 10 次请求有 9 次打到 8080、1 次打到 8088。
    * 其他策略：`ip_hash`（同一 IP 固定打同一台，缓解 session 问题）、`least_conn`（连接数最少优先）。
    * 当前只启用了 8080 一个节点，本质还是转发，但配置已为水平扩容留好位置。

**③ 静态资源（前端页面）**

```nginx
location / {
    root html/sky;
    index index.html index.htm;
}
```

    访问 `http://localhost/` 时到 Nginx 安装目录下的 `html/sky/` 找文件，`index.html` 是入口。前端重新打包后，把新的 dist 内容覆盖进 `html/sky` 即可，不用重启 Nginx。

**④ 管理端接口反向代理（带路径重写）**

```nginx
location /api/ {
    proxy_pass http://localhost:8080/admin/;
}
```

    * 前端（管理端）请求 `/api/employee/login`，而后端接口是 `/admin/employee/login`；
    * `proxy_pass` 结尾**带 `/`**，Nginx 会把 location 匹配到的 `/api/` 替换成 `/admin/`，完成路径重写；
    * 这里直接写 `localhost:8080` 而没走 upstream，想用负载均衡应改成 `http://webservers/admin/`（下面那行注释就是备用写法）。

**⑤ 用户端接口反向代理（路径原样透传）**

```nginx
location /user/ {
    proxy_pass http://webservers/user/;
}
```

    前端请求 `/user/user/login`，转发后仍是 `/user/user/login`（location 前缀与 proxy_pass 后缀一致，相当于不改写），走 upstream 因此享受负载均衡。

**⑥ WebSocket 代理**

```nginx
location /ws/ {
    proxy_pass http://webservers/ws/;
    proxy_http_version 1.1;                              # WebSocket 握手必须 1.1
    proxy_read_timeout 3600s;                            # 长连接空闲超时
    proxy_set_header Upgrade $http_upgrade;              # 透传 Upgrade
    proxy_set_header Connection "$connection_upgrade";   # 配合 map 使用
}
```

## 4)关键点与常见坑

1. **`proxy_pass` 结尾带不带 `/` 完全不一样**
    * 带斜杠：`location /api/ { proxy_pass http://localhost:8080/admin/; }` → 请求 `/api/x` 变成 `/admin/x`（匹配部分被替换）；
    * 不带斜杠：`proxy_pass http://localhost:8080;` → `/api/x` 原样拼在后面，仍带 `/api` 前缀发给后端，后端没有这个前缀就是 404。

2. **WebSocket 三件套（少一个都不行）**
    * `proxy_http_version 1.1`：HTTP/1.0 不支持 Upgrade，不写握手直接失败；
    * `proxy_set_header Upgrade` + `proxy_set_header Connection`：不写会返回 400；
    * `proxy_read_timeout`：Nginx 默认 60 秒无数据就断开，而来单推送可能几小时才有一条消息，必须改大（本项目 3600s），否则表现为"页面放一会儿就收不到来单提醒了"。

3. **不要用 `location /` 兜住所有接口**：那样 `/api/`、`/user/` 的请求也会去 `html/sky` 找静态文件而 404。Nginx 的 location 是**最长前缀优先**，`location /` 只是兜底。

4. **常见报错对照**

| 现象 | 原因 |
| --- | --- |
| 502 Bad Gateway | 后端没启动，或 upstream 里的端口不通 |
| 接口 404 | `proxy_pass` 路径重写不对，或前后端请求方法不一致（GET/POST 用混） |
| 打开首页 404 / 白屏 | `root html/sky` 路径不对，前端 dist 没放进去 |
| WebSocket 连不上 / 秒断 | 缺 WebSocket 三件套，或 `proxy_read_timeout` 太小 |
| 改了配置不生效 | 忘记执行 `nginx -s reload` |

5. **为什么要有 Nginx，不能前端直接调 8080？**
    * **同源**：页面和接口都在 80 端口，浏览器不认为跨域，省去跨域配置；
    * **解耦**：后端 IP/端口变化只改 Nginx，前端不用重新打包；
    * **性能**：静态文件由 Nginx 高效返回（配置里 `sendfile on`），不占用 Java 线程；
    * **扩展**：加机器只需往 upstream 加一行，即实现负载均衡。

## 5)常用运维命令与请求链路

```bash
nginx -t                  # 校验配置语法（改完配置先跑这个）
start nginx               # Windows 启动（Linux: ./nginx）
nginx -s reload           # 重载配置，不中断已有连接
nginx -s stop             # 快速停止
nginx -s quit             # 优雅停止（处理完已有请求再退出）
tasklist | findstr nginx  # Windows 查看进程是否在运行
```

* 本项目 Nginx 目录：`D:\811nginx\nginx-1.20.2`，前端产物在 `html\sky`，配置文件 `conf\nginx.conf`。
* **本地调试小技巧**：`/doc.html`（knife4j 接口文档）没有配反向代理，要走 `http://localhost:8080/doc.html` 直连后端，从 80 端口访问不到。
* 完整请求链路：

```
浏览器 http://localhost/                   → Nginx(80) 返回 html/sky 静态页面
浏览器 http://localhost/api/employee/login → Nginx 转发 → Tomcat(8080) /admin/employee/login → MySQL
小程序 http://localhost/user/dish/list     → Nginx 转发 → Tomcat(8080) /user/dish/list       → Redis 命中 / MySQL
浏览器 ws://localhost/ws/1                 → Nginx 升级为 WebSocket → 后端 WebSocketServer
```

---

# H.常用注解说明

> 项目中每个注解"为什么加、加了有什么用"，按类别汇总。注解本身不增加功能，只是给框架看的"标记"，真正的逻辑由框架扫描到注解后执行。

## 1)Spring / Spring Boot 核心注解

| 注解 | 作用 | 本项目使用位置 |
| --- | --- | --- |
| `@SpringBootApplication` | 启动类组合注解，等价于 `@Configuration` + `@EnableAutoConfiguration` + `@ComponentScan`，自动扫描启动类所在包及子包 | `SkyApplication` |
| `@Configuration` | 声明配置类，类中被 `@Bean` 标记的方法会被容器调用，返回值注册成 Bean | `WebMvcConfiguration`、`RedisConfiguration`、`WebSocketConfiguration`、`OssConfiguration` |
| `@Bean` | 把方法返回值交给 Spring 容器管理，方法名即 Bean 名 | `redisTemplate`、`docket1/docket2`、`ossUtil`、`webSocketServer` |
| `@Component` | 通用组件注解，交给 Spring 管理 | `WebSocketServer`、`OrderTask`、`AutoFillAspect` |
| `@Service` | 语义化的 `@Component`，标注业务层实现类 | `service/impl` 各实现类 |
| `@Autowired` | 按类型自动注入依赖（被 `@Component` 家族注解标记的类才能被注入） | 各层字段注入 |
| `@ConditionalOnMissingBean` | 容器中不存在该类型 Bean 时才注册，避免覆盖用户自定义配置 | `OssConfiguration#ossUtil` |
| `@ConfigurationProperties(prefix = "sky.jwt")` | 把 yml 中 `sky.jwt.*` 批量绑定到类属性 | `JwtProperties`、`AliOssProperties`、`WeChatProperties` 等 |
| `@Transactional` | 声明式事务：方法内抛运行时异常时整体回滚，多表写操作必需 | 菜品、套餐、订单、地址簿的写方法 |
| `@EnableTransactionManagement` | 开启注解式事务（`@Transactional` 生效的前提） | `SkyApplication` |
| `@EnableCaching` | 开启缓存注解（`@Cacheable`/`@CacheEvict` 生效的前提） | `SkyApplication` |
| `@EnableScheduling` | 开启定时任务（`@Scheduled` 生效的前提） | `SkyApplication` |

> 为什么有些 Bean 用 `@Component` 而不是在配置类里 `@Bean`：自己写的业务类直接在类上加注解最简单；而 `RedisTemplate`、`OSSClient`、`Docket` 这类**第三方类**改不了源码，只能在配置类里用 `@Bean` 手工构造。

## 2)Web 层注解

| 注解 | 作用 |
| --- | --- |
| `@RestController` | `@Controller` + `@ResponseBody` 的组合，方法返回值直接序列化成 JSON 写回响应体 |
| `@RequestMapping("/admin/report")` | 类级映射，与方法上的映射拼接成完整路径 |
| `@GetMapping` / `@PostMapping` / `@PutMapping` / `@DeleteMapping` | 分别对应 GET / POST / PUT / DELETE 请求，查询用 GET、新增用 POST、修改用 PUT、删除用 DELETE |
| `@DateTimeFormat(pattern = "yyyy-MM-dd")` | 把 URL 上的日期字符串（`2026-09-01`）转成 `LocalDate`，不加会报参数类型转换异常 |
| `@RestControllerAdvice` | 全局异常处理器类（`@ControllerAdvice` + `@ResponseBody`），作用于所有 Controller |
| `@ExceptionHandler` | 标在方法上，参数类型即要捕获的异常类型（不写 value 时按参数推断） |

> **Bean 名冲突**：项目里管理端和用户端各有一套 `OrderController`、`CategoryController`、`DishController` 等同名类，Java 允许（包不同），但 Spring 默认用"类名首字母小写"作 Bean 名，会撞名启动失败 —— 所以用 `@RestController("adminOrderController")` 显式起别名。

## 3)持久层注解（MyBatis）

| 注解 | 作用 |
| --- | --- |
| `@Mapper` | 标记 Mapper 接口，MyBatis 启动时用 JDK 动态代理为它生成实现类，业务层才能注入 |
| `@Select` / `@Insert` / `@Update` / `@Delete` | 直接在接口方法上写简单 SQL，省去 XML |
| `@Param("ids")` | 方法有多个参数、或参数是集合时给参数起名，XML 中用 `#{ids}` 引用（如 `deleteByIds(@Param("ids") List<Long> ids)`） |
| `@AutoFill(OperationType.INSERT)` | 自定义注解，标记需要自动填充公共字段的 Mapper 方法，由切面读取 |

> 简单 SQL 用注解，**动态 SQL**（`<if>`、`<where>`、`<foreach>`）必须写在 `resources/mapper/*.xml`，且 XML 的 `namespace` 要与 Mapper 接口全限定名一致。

## 4)Lombok 注解

| 注解 | 作用 |
| --- | --- |
| `@Data` | 编译期生成 getter/setter、`toString`、`equals`、`hashCode` |
| `@Slf4j` | 生成 `private static final Logger log`，直接用 `log.info(...)` |
| `@Builder` | 生成建造者：`TurnoverReportVO.builder().dateList(...).build()`，统计接口的 VO 都这么构造 |
| `@NoArgsConstructor` / `@AllArgsConstructor` | 生成无参 / 全参构造方法 |

> 注意 `@Builder` 会隐式覆盖无参构造，若该类还要被 Jackson 反序列化（如各种 DTO），必须补 `@NoArgsConstructor`，否则报 `no default constructor`。

## 5)AOP 与自定义注解

| 注解 | 作用 |
| --- | --- |
| `@Aspect` | 声明这是一个切面类 |
| `@Pointcut("execution(* com.sky.mapper.*.*(..)) && @annotation(com.sky.annotation.AutoFill)")` | 定义切入点：拦截 mapper 包下、被 `@AutoFill` 标记的所有方法 |
| `@Before("autoFillPointcut()")` | 前置通知，在目标方法（如 `insert`）执行前完成字段填充 |
| `@Target(ElementType.METHOD)` | 元注解，限定自定义注解只能标在方法上 |
| `@Retention(RetentionPolicy.RUNTIME)` | 元注解，限定注解保留到运行时，否则反射读不到 |

## 6)任务、WebSocket 与缓存注解

| 注解 | 作用 |
| --- | --- |
| `@Scheduled(cron = "0 * * * * ?")` | 按 cron 表达式（秒 分 时 日 月 周）定时执行，需 `@EnableScheduling` |
| `@ServerEndpoint("/ws/{sid}")` | 声明 WebSocket 服务端端点，客户端连该路径即建立长连接 |
| `@OnOpen` / `@OnMessage` / `@OnClose` | 连接建立 / 收到消息 / 连接关闭三个回调 |
| `@PathParam("sid")` | 取路径占位符 `{sid}` 的值，作为会话标识 |
| `@Cacheable(cacheNames = "setmealCache", key = "#categoryId")` | 先查缓存，命中直接返回、不执行方法体；未命中才执行并写入缓存 |
| `@CacheEvict(cacheNames = "setmealCache", key = "#setmealDTO.categoryId")` | 按 key 精确清除某分类的缓存 |
| `@CacheEvict(cacheNames = "setmealCache", allEntries = true)` | 清空 `setmealCache` 下所有 key（新增、删除、批量变更时用） |

> `key = "#categoryId"` 中的 `#` 是 **SpEL 表达式**，取的是方法参数名对应的值，最终 Redis 里的 key 形如 `setmealCache::12`。

## 7)测试与接口文档注解

| 注解 | 作用 |
| --- | --- |
| `@Test` | 标注 JUnit 测试方法 |
| `@Api(tags = "数据统计接口")` | knife4j/Swagger 给一个 Controller 分组命名 |
| `@ApiOperation("营业额统计")` | 给单个接口写说明，显示在接口文档页面上 |
| `@ApiModel` / `@ApiModelProperty` | 给实体类 / 字段加说明，出现在文档的模型定义里 |
| `@JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")` | 控制单个字段的 JSON 日期格式（如 `OrdersSubmitDTO` 的下单时间） |

## 8)一眼看懂：一个请求经过的注解链

以"管理端查询营业额统计"为例：

```
@RestController + @RequestMapping("/admin/report")     ← 确定 URL 前缀与 JSON 响应
    @GetMapping("/turnoverStatistics")                ← 确定 HTTP 方法与子路径
        @DateTimeFormat 把 URL 参数转成 LocalDate       ← 参数绑定
            @ApiOperation 写文档                          ← 接口文档
                ──► ReportServiceImpl（@Service 交给容器管理）
                        └─ @Transactional（若为写操作）
                            └─► OrderMapper（@Mapper 生成代理）
                                    └─ XML 中 <if> 动态拼 SQL，配合 @AutoFill 填公共字段
                                        └─► MySQL / Redis
```

---

# I.待办与已知问题

## 1)尚未开发

* **微信支付真实对接**：`paymentSuccess` 为本地调试版，直接置为支付成功。
* **报表预览**：统计接口已就绪，前端 echarts 展示部分待联调。

## 2)已修复的问题（2026-09-18）

* **`UserMapper.xml#countByMap` 参数名不匹配（已修复）**：原写法 `<if test="end != null"> and create_time &lt;= #{endTime}` 中占位符写成了 `endTime`，而 Map 里的 key 是 `end`，MyBatis 会绑定成 null，导致 `create_time <= NULL` 恒不成立，**用户统计的 totalUserList、newUserList 会全部返回 0**，工作台的"新增用户"同样为 0。现已改为 `#{end}`。

* **日期集合多算一天（已修复）**：`getUserStatistics`、`getOrderStatistics` 原写法

```java
dateList.add(begin);
while (!begin.isAfter(end)) {
    begin = begin.plusDays(1);
    dateList.add(begin);
}
```

    在 `dateList` 已放入 begin 的前提下又循环追加，最终会多出 `end + 1` 这一天（例如查询 1-3 号返回 `1,2,3,4`）。现统一改为"先加入当天日期、再向后推一天"：

```java
while (!begin.isAfter(end)) {
    dateList.add(begin);
    begin = begin.plusDays(1);
}
```

* **`getOrderStatistics` 的 `reduce(...).get()`（已修复）**：日期集合为空时 `Optional.get()` 会抛 `NoSuchElementException`，已改为 `reduce(Integer::sum).orElse(0)`。

* **`getTurnoverStatistics` 的循环边界（已修复）**：原 `while (!begin.equals(end))` 在 `begin > end`（前端把 begin、end 传反）时会死循环。现已与另外两个统计方法统一为"先加入当天日期、再向后推一天"的 `isAfter` 写法，三个方法的日期集合构造方式完全一致。

* **订单号 = 收货手机号（已修复）**：`orders.setNumber(addressBook.getPhone())` 改为 `System.currentTimeMillis() + 4 位随机数`，避免同一手机号多笔订单订单号重复；`OrderMapper#getByNumber` 与 `paymentSuccess` 里描述旧行为的注释同步更新。

* **`DishServicempI`、`ReditsConfiguration` 拼写（已修复）**：用 `git mv` 重命名为 `DishServiceImpl.java`、`RedisConfiguration.java`，类名同步修改（`git status` 显示为 `R` 重命名，git 历史保留）。

* **导出报表的明细数据未按天取值（已修复）**：`ReportServiceImpl#exportBusinessData` 的 30 行明细循环里，查询用的是**外层 30 天区间**的 `beginTime`/`endTime`，导致 30 行明细的数据完全一样（都是这 30 天的汇总值），只有日期列在变，`date` 变量算了却没用上。现已改为在循环内按 `date` 取当天区间再查询：

```java
LocalDate date = dateBegin.plusDays(i);
LocalDateTime beginOfDay = LocalDateTime.of(date, LocalTime.MIN);
LocalDateTime endOfDay   = LocalDateTime.of(date, LocalTime.MAX);
BusinessDataVO businessData = workspaceService.getBusinessData(beginOfDay, endOfDay);
```

## 3)仍待处理

* **统计接口缺参数校验**：修复后 `begin > end` 不再死循环，但会"静默返回空数据"。建议在 Controller 层加参数校验（`@NotNull` 或区间合法性判断），直接返回 `Result.error("日期区间不合法")`，避免前端拿到一串空图表还以为是没数据。
* **定时任务没有分布式锁**：`OrderTask` 的两个任务在多实例部署时会各跑一遍（结果幂等但白做），建议引入 Redisson 分布式锁，或只让一个实例执行定时任务。
* **缓存更新策略较粗**：菜品缓存 `keys("dish_*")` 全量清空、套餐缓存 `allEntries = true` 全清，并发写时命中率抖动；且都是"先改库、再清缓存"，集群环境下存在短暂不一致窗口。另外缓存都没有兜底过期时间（详见 F 节第 6 条）。
* **配置文件中的明文密钥已提交到 git**：`application-dev.yml` 里的 OSS `access-key-secret`、微信 `secret`、百度地图 `ak`、数据库密码都是明文，且该文件已被 git 跟踪（`git ls-files sky-server/src/main/resources/` 能查到），也就是说**这些密钥已经进入 git 历史**。建议：改成环境变量或不入库的本地配置文件（`.gitignore` 排除，另建 `application-dev.yml.example` 模板），并到阿里云 / 微信 / 百度控制台**重置这些密钥**，必要时用 `git filter-repo` 清理历史。
* **未做联调验证**：以上修改只做了编译验证（`mvn clean compile` 通过），没有启动服务连数据库跑一遍，统计数据的实际数值待联调确认。

## 4)代码规范层面的建议

* 建议提交前把 MyBatis 日志级别打开（`logging.level.com.sky.mapper: debug`），核对实际执行的 SQL 是否符合预期——本次 `#{endTime}` 就是"能跑但语义错"的典型：不报错，但结果恒为 0。
* **重命名类文件后记得 `mvn clean` 或在 IDEA 里 Rebuild**：否则 `target/classes` 里会残留旧的 `DishServicempI.class`、`ReditsConfiguration.class`，Spring 扫描到会多注册一个 `DishService` Bean（注入时报 `NoUniqueBeanDefinitionException`）和一个同名的 `redisTemplate` Bean，应用直接起不来。

---

# J.完结

## 后端代码开发完毕

**完结时间：2026-09-18**

| 项目 | 内容 |
| --- | --- |
| 完结日期 | 2026-09-18 |
| 最后一个提交 | `5d85132 导出运营数据报表`（2026-09-18 22:48） |
| 完结后修复 | 导出报表明细数据未按天取值（2026-09-18，编译验证通过，待提交） |
| 仓库 | https://github.com/WES-TO/sky-take-out（private） |
| 分支 | master |

## 完成范围

| 端 | 已开发功能 |
| --- | --- |
| 管理端 | 员工管理、分类管理、菜品管理（含口味）、套餐管理、店铺营业状态、订单管理（搜索/统计/接单/拒单/取消/派送/完成）、数据统计（营业额 / 用户 / 订单 / Top10 销量）、工作台（今日数据 + 订单 / 菜品 / 套餐总览）、运营数据报表导出 |
| 用户端 | 微信登录、分类 / 菜品 / 套餐浏览（Redis 缓存）、购物车、地址簿、下单、支付（本地调试版）、历史订单、订单详情、取消订单、再来一单、催单 |
| 基础设施 | JWT 双拦截器、全局异常处理、AOP 公共字段自动填充、Spring Task 定时任务、WebSocket 来单提醒 / 催单、Nginx 反向代理与 WebSocket 转发 |

## 技术栈回顾

Spring Boot 2.7.3 · Spring MVC · MyBatis · MySQL · Druid · PageHelper · Redis + Spring Cache · Spring Task · WebSocket · POI · 阿里云 OSS · 百度地图开放平台 · JWT · Lombok · knife4j · Nginx

## 部署链路

```
浏览器/H5 ──► Nginx(80) ──┬─► 静态资源 html/sky
                          ├─► /api/  ──► Tomcat(8080) /admin/**  ──► MySQL
                          ├─► /user/ ──► Tomcat(8080) /user/**   ──► Redis / MySQL
                          └─► /ws/   ──► Tomcat(8080) WebSocket
```

## 后续可做（非阻塞项）

* 前端 echarts 展示与导出按钮联调；
* 微信支付真实对接（替换当前的本地调试版支付）；
* 统计接口补参数校验（见 I 节"仍待处理"）；
* 缓存加兜底 TTL、定时任务加分布式锁；
* 配置文件中的明文密钥外置并重置（见 I 节）。
