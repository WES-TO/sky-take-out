package com.sky.properties;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

/**
 * 门店配置
 */
@Component
@ConfigurationProperties(prefix = "sky.shop")
@Data
public class ShopProperties {

    // 门店地址
    private String address;
}