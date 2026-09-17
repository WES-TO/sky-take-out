package com.sky.service;

import com.sky.vo.TurnoverReportVO;

import java.time.LocalDate;

public interface ReportService {

    /**
     * 统计订单营业额
     * @param begin 开始日期
     * @param end 结束日期
     * @return 订单营业额统计VO
     */
    TurnoverReportVO getTurnoverStatistics(LocalDate begin, LocalDate end);
}
