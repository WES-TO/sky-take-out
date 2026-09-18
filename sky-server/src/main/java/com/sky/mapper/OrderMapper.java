package com.sky.mapper;

import com.github.pagehelper.Page;
import com.sky.dto.GoodsSalesDTO;
import com.sky.dto.OrdersPageQueryDTO;
import com.sky.entity.Orders;
import com.sky.vo.OrderVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@Mapper
public interface OrderMapper {

    /**
     * 插入订单数据
     * @param orders
     */
    void insert(Orders orders);

    /**
     * 分页查询订单基本信息
     * @param ordersPageQueryDTO
     * @return
     */
    Page<OrderVO> pageQuery(OrdersPageQueryDTO ordersPageQueryDTO);

    /**
     * 根据id查询订单
     * @param id
     */
    @Select("select * from orders where id = #{id}")
    Orders getById(Long id);

    /**
     * 动态更新订单
     * @param orders
     */
    void update(Orders orders);

    /**
     * 根据状态查询订单数量
     * @param status
     * @return
     */
    @Select("select count(*) from orders where status = #{status}")
    Integer countStatus(Integer status);

    /**
     * 根据订单号查询订单(订单号已保证唯一,order by id desc limit 1 仅作兜底)
     * @param number
     * @return
     */
    @Select("select * from orders where number = #{number} order by id desc limit 1")
    Orders getByNumber(String number);

    /**
     * 根据状态和订单创建时间查询超时订单
     * @param orderTime
     */
    @Select("select * from orders where status = #{status} and order_time < #{orderTime}")
    List<Orders> getByStatusAndOrderTimeLT(Integer status, LocalDateTime orderTime);

    /**
     * 根据动态条件统计订单营业额
     * @param map 包含begin,end,status的Map
     * @return 订单营业额
     */
    //小于 &lt;
    //大于 &gt;
    //小于等于 &lt;=;
    //大于等于 &gt;=;
    Double sumByMap(Map map);

    /**
     * 根据动态条件统计订单数量
     * @param map
     * @return
     */
    Integer countByMap(Map map);

    /**
     * 统计Top10菜品销量
     * @param begin 开始日期
     * @param end 结束日期
     * @return
     */
    List<GoodsSalesDTO> getTop10Sales(LocalDateTime begin, LocalDateTime end);
}
