# A.技术

## 1)用户层

H5、Vue.js、ElementUI、apache echarts(展示图表)

## 2)网关层

Nginx(http服务器),作用:负载均衡、反向代理、缓存、压缩等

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
