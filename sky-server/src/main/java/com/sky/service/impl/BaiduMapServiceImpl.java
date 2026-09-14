package com.sky.service.impl;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.sky.constant.MessageConstant;
import com.sky.exception.OrderBusinessException;
import com.sky.properties.BaiduProperties;
import com.sky.service.BaiduMapService;
import com.sky.utils.HttpClientUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;

@Service
@Slf4j
public class BaiduMapServiceImpl implements BaiduMapService {

    // 地理编码接口（地址 -> 经纬度）
    private static final String GEOCODING_URL = "https://api.map.baidu.com/geocoding/v3/";

    // 驾车路线规划（lite 版）接口
    private static final String DIRECTION_URL = "https://api.map.baidu.com/directionlite/v1/driving";

    @Autowired
    private BaiduProperties baiduProperties;

    @Override
    public double getDrivingDistance(String originAddress, String destinationAddress) {
        // 1. 地址 -> 经纬度
        String originCoordinate = geocode(originAddress);
        String destinationCoordinate = geocode(destinationAddress);

        // 2. 经纬度 -> 路线规划 -> 距离
        return getDistance(originCoordinate, destinationCoordinate);
    }

    /**
     * 地理编码：把地址转换成经纬度，返回 "lat,lng"
     */
    private String geocode(String address) {
        Map<String, String> paramMap = new HashMap<>();
        paramMap.put("address", address);
        paramMap.put("output", "json");
        paramMap.put("ak", baiduProperties.getAk());

        String result = HttpClientUtil.doGet(GEOCODING_URL, paramMap);
        JSONObject jsonObject = JSON.parseObject(result);

        if (jsonObject == null || !"0".equals(jsonObject.getString("status"))) {
            log.error("地理编码失败, address={}, result={}", address, result);
            throw new OrderBusinessException(MessageConstant.ADDRESS_RESOLVE_FAILED);
        }

        JSONObject location = jsonObject.getJSONObject("result").getJSONObject("location");
        String lng = location.getString("lng");
        String lat = location.getString("lat");
        return lat + "," + lng;
    }

    /**
     * 路线规划：根据起终点经纬度获取驾车距离（单位：米）
     */
    private double getDistance(String origin, String destination) {
        Map<String, String> paramMap = new HashMap<>();
        paramMap.put("origin", origin);            // 格式：lat,lng
        paramMap.put("destination", destination);  // 格式：lat,lng
        paramMap.put("ak", baiduProperties.getAk());

        String result = HttpClientUtil.doGet(DIRECTION_URL, paramMap);
        JSONObject jsonObject = JSON.parseObject(result);

        if (jsonObject == null || !"0".equals(jsonObject.getString("status"))) {
            log.error("路线规划失败, origin={}, destination={}, result={}", origin, destination, result);
            throw new OrderBusinessException(MessageConstant.ROUTE_PLAN_FAILED);
        }

        JSONArray routes = jsonObject.getJSONObject("result").getJSONArray("routes");
        if (routes == null || routes.isEmpty()) {
            throw new OrderBusinessException(MessageConstant.ROUTE_PLAN_FAILED);
        }

        // distance 单位是米
        return routes.getJSONObject(0).getDoubleValue("distance");
    }
}