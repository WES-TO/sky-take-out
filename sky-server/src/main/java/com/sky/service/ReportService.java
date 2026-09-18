package com.sky.service;

import com.sky.vo.OrderReportVO;
import com.sky.vo.SalesTop10ReportVO;
import com.sky.vo.TurnoverReportVO;
import com.sky.vo.UserReportVO;

import javax.servlet.http.HttpServletResponse;
import java.time.LocalDate;

public interface ReportService {

    /**
     * 统计订单营业额
     * @param begin 开始日期
     * @param end 结束日期
     * @return 订单营业额统计VO
     */
    TurnoverReportVO getTurnoverStatistics(LocalDate begin, LocalDate end);

    /**
     * 统计用户数量
     * @param begin 开始日期
     * @param end 结束日期
     * @return 用户统计VO
     */
    UserReportVO getUserStatistics(LocalDate begin, LocalDate end);

    /**
     * 统计订单数量
     * @param begin 开始日期
     * @param end 结束日期
     * @return 订单统计VO
     */
    OrderReportVO getOrderStatistics(LocalDate begin, LocalDate end);

    /**
     * 统计Top10菜品销量
     * @param begin 开始日期
     * @param end 结束日期
     * @return Top10菜品销量统计VO
     */
    SalesTop10ReportVO getTop10Sales(LocalDate begin, LocalDate end);

    /**
     * 导出运营数据报表
     * @param response
     */
    void exportBusinessData(HttpServletResponse response);
}
