package com.sky.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.socket.server.standard.ServerEndpointExporter;

/**
 * WebSocket配置类，用于注册WebSocket的Bean
 */
@Configuration
public class WebSocketConfiguration {

    /**
     * 注册 WebSocket 的 ServerEndpointExporter
     * 如果没有这个 Bean，@ServerEndpoint 注解不会生效
     * @return
     */
    @Bean
    public ServerEndpointExporter serverEndpointExporter() {

        return new ServerEndpointExporter();
    }

}

/**
 * ServerEndpointExporter 的底层，
 * 就是一个“Spring Bean 与 Java 标准 WebSocket 容器（ServerContainer）之间的桥接器”。
 * 它利用 Spring 的生命周期回调，扫描 @ServerEndpoint Bean，
 * 并调用 Tomcat 的 WsServerContainer.addEndpoint() 把端点注册进去，
 * 从而让 WebSocket 服务在内嵌 Tomcat 中真正生效。
 */
