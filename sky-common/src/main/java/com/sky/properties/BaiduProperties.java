package com.sky.properties;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

/**
 * 百度地图配置
 */
@Component
@ConfigurationProperties(prefix = "sky.baidu")
@Data
public class BaiduProperties {

    // 服务端 AK
    private String ak;
}