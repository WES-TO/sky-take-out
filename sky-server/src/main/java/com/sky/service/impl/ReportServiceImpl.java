package com.sky.service.impl;

import com.sky.dto.GoodsSalesDTO;
import com.sky.entity.Orders;
import com.sky.mapper.OrderMapper;
import com.sky.mapper.UserMapper;
import com.sky.service.ReportService;
import com.sky.vo.OrderReportVO;
import com.sky.vo.SalesTop10ReportVO;
import com.sky.vo.TurnoverReportVO;
import com.sky.vo.UserReportVO;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@Slf4j
public class ReportServiceImpl implements ReportService {

    @Autowired
    private UserMapper userMapper;

    @Autowired
    private OrderMapper orderMapper;

    /**
     * 统计订单营业额
     *
     * @param begin 开始日期
     * @param end   结束日期
     * @return 订单营业额统计VO
     */
    @Override
    public TurnoverReportVO getTurnoverStatistics(LocalDate begin, LocalDate end) {
        // 当前集合用于存放从begin到end范围内的每天的日期
        List<LocalDate> dateList = new ArrayList();

        // 先放入当天日期再向后推一天,保证日期集合为[begin, end];begin>end时集合为空,不会死循环
        while (!begin.isAfter(end)) {
            dateList.add(begin);
            begin = begin.plusDays(1);
        }

        //存放每天的营业额数据
        List<Double> turnoverList = new ArrayList<>();

        for (LocalDate date : dateList) {
            //查询date日期对应的营业额数据，营业额是指:状态为已完成”的订单金额合计
            LocalDateTime beginTime = LocalDateTime.of(date, LocalTime.MIN);
            LocalDateTime endTime = LocalDateTime.of(date, LocalTime.MAX);

            //select sum(amount) from orders where ordertime >beginTimeand ordertime < endTime and status = 5
            Map map = new HashMap();
            map.put("begin", beginTime);
            map.put("end", endTime);
            map.put("status", Orders.COMPLETED);
            Double turnover = orderMapper.sumByMap(map);
            //如果营业额为null，说明该日期没有已完成订单，营业额为0
            if (turnover == null) {
                turnover = 0.0;
            }

            turnoverList.add(turnover);
        }

        //封装返回结果
        return TurnoverReportVO
                .builder()
                .dateList(StringUtils.join(dateList, ","))
                .turnoverList(StringUtils.join(turnoverList, ","))
                .build();
    }

    /**
     * 统计用户数量
     *
     * @param begin 开始日期
     * @param end   结束日期
     * @return 用户统计VO
     */
    @Override
    public UserReportVO getUserStatistics(LocalDate begin, LocalDate end) {
        // 当前集合用于存放从begin跳end范围内的每天的日期
        List<LocalDate> dateList = new ArrayList();

        //先放入当天的日期再向后推一天,保证日期集合为[begin, end],不会多出end之后的一天
        while (!begin.isAfter(end)) {
            dateList.add(begin);
            begin = begin.plusDays(1);
        }

        //存放每天的用户总数据
        List<Integer> totalUserList = new ArrayList<>();
        //存放每天的新增用户数量数据
        List<Integer> newUserList = new ArrayList<>();

        for (LocalDate date : dateList) {
            //查询date日期对应的用户数量数据，用户数量是指:状态为已完成”的订单用户数量合计
            LocalDateTime beginTime = LocalDateTime.of(date, LocalTime.MIN);
            LocalDateTime endTime = LocalDateTime.of(date, LocalTime.MAX);

            Map map = new HashMap();

            map.put("end", endTime);
            //总用户数量
            Integer totalUser = userMapper.countByMap(map);

            map.put("begin", beginTime);
            //新增用户数量
            Integer newUser = userMapper.countByMap(map);


            totalUserList.add(totalUser);
            newUserList.add(newUser);

        }

        return UserReportVO
                .builder()
                .dateList(StringUtils.join(dateList, ","))
                .totalUserList(StringUtils.join(totalUserList, ","))
                .newUserList(StringUtils.join(newUserList, ","))
                .build();
    }

    /**
     * 统计订单数量
     *
     * @param begin 开始日期
     * @param end   结束日期
     * @return 订单统计VO
     */
    @Override
    public OrderReportVO getOrderStatistics(LocalDate begin, LocalDate end) {
        List<LocalDate> dateList = new ArrayList();
        //先放入当天的日期再向后推一天,保证日期集合为[begin, end],不会多出end之后的一天
        while (!begin.isAfter(end)) {
            dateList.add(begin);
            begin = begin.plusDays(1);
        }

        //存放每天的订单数量数据
        List<Integer> orderCountList = new ArrayList<>();
        //存放每天的有效订单数量数据
        List<Integer> validOrderCountList = new ArrayList<>();

        for (LocalDate date : dateList) {
           //查询每天的订单数量数据
            LocalDateTime beginTime = LocalDateTime.of(date, LocalTime.MIN);
            LocalDateTime endTime = LocalDateTime.of(date, LocalTime.MAX);
            Integer orderCount = getOrderCount(beginTime, endTime, null);

           //查询每天的有效订单数量数据
            Integer validOrderCount = getOrderCount(beginTime, endTime, Orders.COMPLETED);

            orderCountList.add(orderCount);
            validOrderCountList.add(validOrderCount);
        }

        //计算时间范围内的订单总数
        //reduce方法用于对流中的元素进行累加操作,orElse(0)用于兜底:日期集合为空(begin>end)时直接返回0
        Integer totalOrderCount = orderCountList.stream().reduce(Integer::sum).orElse(0);

        //计算时间范围内的有效订单数
        Integer validOrderCount = validOrderCountList.stream().reduce(Integer::sum).orElse(0);

        Double orderCompletionRate = 0.0;

        if (totalOrderCount != 0) {
            //计算订单完成率
            orderCompletionRate = validOrderCount.doubleValue() / totalOrderCount.doubleValue();
        }

        return OrderReportVO
                .builder()
                .dateList(StringUtils.join(dateList, ","))
                .orderCountList(StringUtils.join(orderCountList, ","))
                .validOrderCountList(StringUtils.join(validOrderCountList, ","))
                .totalOrderCount(totalOrderCount)
                .validOrderCount(validOrderCount)
                .orderCompletionRate(orderCompletionRate)
                .build();

    }

    /**
     * 根据动态条件统计订单数量
     * @param begin
     * @param end
     * @param status
     * @return
     */
    private Integer getOrderCount(LocalDateTime begin, LocalDateTime end, Integer status) {
        Map map = new HashMap();
        map.put("begin", begin);
        map.put("end", end);
        map.put("status", status);

        return  orderMapper.countByMap(map);
    }

    /**
     * 统计Top10菜品销量
     * @param begin 开始日期
     * @param end 结束日期
     * @return Top10菜品销量统计VO
     */
    @Override
    public SalesTop10ReportVO getTop10Sales(LocalDate begin, LocalDate end) {
        LocalDateTime beginTime = LocalDateTime.of(begin, LocalTime.MIN);
        LocalDateTime endTime = LocalDateTime.of(end, LocalTime.MAX);

        List<GoodsSalesDTO> top10Sales = orderMapper.getTop10Sales(beginTime, endTime);
        List<String> names = top10Sales.stream().map(GoodsSalesDTO::getName).collect(Collectors.toList());
        String nameStr = StringUtils.join(names, ",");

        List<Integer> numbers = top10Sales.stream().map(GoodsSalesDTO::getNumber).collect(Collectors.toList());
        String numberStr = StringUtils.join(numbers, ",");

        //返回Top10菜品销量统计VO
        return SalesTop10ReportVO
                .builder()
                .nameList(nameStr)
                .numberList(numberStr)
                .build();
    }
}