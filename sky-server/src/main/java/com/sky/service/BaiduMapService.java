package com.sky.service;

public interface BaiduMapService {

    /**
     * 计算两个地址之间的驾车距离
     * @param originAddress      起点地址（门店地址）
     * @param destinationAddress 终点地址（收货地址）
     * @return 距离，单位：米
     */
    double getDrivingDistance(String originAddress, String destinationAddress);
}