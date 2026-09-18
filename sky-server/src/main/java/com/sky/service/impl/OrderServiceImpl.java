package com.sky.service.impl;

import com.alibaba.fastjson.JSON;
import com.github.pagehelper.Page;
import com.github.pagehelper.PageHelper;
import com.sky.constant.MessageConstant;
import com.sky.context.BaseContext;
import com.sky.dto.*;
import com.sky.entity.AddressBook;
import com.sky.entity.OrderDetail;
import com.sky.entity.Orders;
import com.sky.entity.ShoppingCart;
import com.sky.exception.AddressBookBusinessException;
import com.sky.exception.OrderBusinessException;
import com.sky.exception.ShoppingCartBusinessException;
import com.sky.mapper.AddressBookMapper;
import com.sky.mapper.OrderDetailMapper;
import com.sky.mapper.OrderMapper;
import com.sky.mapper.ShoppingCartMapper;
import com.sky.properties.ShopProperties;
import com.sky.result.PageResult;
import com.sky.service.BaiduMapService;
import com.sky.service.OrderService;
import com.sky.utils.WeChatPayUtil;
import com.sky.vo.OrderStatisticsVO;
import com.sky.vo.OrderSubmitVO;
import com.sky.vo.OrderVO;
import com.sky.websocket.WebSocketServer;
import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ThreadLocalRandom;
import java.util.stream.Collectors;

@Service
@Slf4j
public class OrderServiceImpl implements OrderService{

    @Autowired
    private OrderMapper orderMapper;

    @Autowired
    private OrderDetailMapper orderDetailMapper;

    @Autowired
    private AddressBookMapper addressBookMapper;

    @Autowired
    private ShoppingCartMapper shoppingCartMapper;

    @Autowired
    private BaiduMapService baiduMapService;

    @Autowired
    private ShopProperties shopProperties;

    @Autowired
    private WebSocketServer webSocketServer;

    private final double MAX_DISTANCE = 5000; // 5公里
    @Autowired
    private WeChatPayUtil weChatPayUtil;

    /**
     * 用户下单
     * @param ordersSubmitDTO
     * @return
     */
    @Transactional
    @Override
    public OrderSubmitVO submitOrder(OrdersSubmitDTO ordersSubmitDTO) {

        //1.处理各种业务异常(地址簿为空、购物车数据为空)
        AddressBook addressBook = addressBookMapper.getById(ordersSubmitDTO.getAddressBookId());
        if(addressBook == null){
            throw new AddressBookBusinessException(MessageConstant.ADDRESS_BOOK_IS_NULL);
        }

        //判断收货地址是否超出配送范围
        checkDeliveryRange(addressBook);

        //查询当前用户的购物车数据
        Long userId = BaseContext.getCurrentId();

        ShoppingCart shoppingCart = new ShoppingCart();
        shoppingCart.setUserId(userId);
        List<ShoppingCart> shoppingCartsList = shoppingCartMapper.list(shoppingCart);

        if(shoppingCartsList == null || shoppingCartsList.size() == 0){
            throw new ShoppingCartBusinessException(MessageConstant.SHOPPING_CART_IS_NULL);
        }

        //2.向订单表插入1条数据
        Orders orders = new Orders();
        BeanUtils.copyProperties(ordersSubmitDTO,orders);
        orders.setOrderTime(LocalDateTime.now());
        orders.setPayStatus(Orders.UN_PAID);
        orders.setStatus(Orders.PENDING_PAYMENT);
        //订单号:时间戳+4位随机数,保证唯一(原来直接用收货手机号,同一手机号多次下单订单号会重复)
        orders.setNumber(System.currentTimeMillis() + String.format("%04d", ThreadLocalRandom.current().nextInt(10000)));
        orders.setConsignee(addressBook.getConsignee());
        orders.setUserId(userId);

        orderMapper.insert(orders);

        //3.向订单明细表插入n条数据
        ArrayList<Object> orderDetailList = new ArrayList<>();

        for (ShoppingCart cart : shoppingCartsList) {
            OrderDetail orderDetail = new OrderDetail();//订单明细
            BeanUtils.copyProperties(cart,orderDetail);
            orderDetail.setOrderId(orders.getId());//设置当前订单明细关联的订单
            orderDetailList.add(orderDetail);
        }

        orderDetailMapper.insertBatch(orderDetailList);

        //4.清空当前用户的购物车数据
        shoppingCartMapper.deleteByUserId(userId);

        //5.封装VO返回结果
        OrderSubmitVO ordersSubmitVO = OrderSubmitVO.builder()
                .id(orders.getId())
                .orderTime(orders.getOrderTime())
                .orderNumber(orders.getNumber())
                .orderAmount(orders.getAmount())
                .build();


        return ordersSubmitVO;
    }

    /**
     * 检查收货地址是否超出配送范围
     * @param addressBook
     */
    private void checkDeliveryRange(AddressBook addressBook) {
        // 拼接用户收货地址：省 + 市 + 区 + 详细地址
        String userAddress = addressBook.getProvinceName()
                + addressBook.getCityName()
                + addressBook.getDistrictName()
                + addressBook.getDetail();

        //门店地址从配置文件中获取
        String shopAddress = shopProperties.getAddress();

        //调用百度地图服务计算距离
        double distance = baiduMapService.getDrivingDistance(userAddress, shopAddress);

        log.info("用户收货地址：{}，门店地址：{}，距离：{}米", userAddress, shopAddress, distance);


        //判断距离是否超出配送范围
        if(distance > MAX_DISTANCE){
            throw new OrderBusinessException(MessageConstant.ORDER_OUT_OF_RANGE);
        }
    }

    /**
     * 历史订单查询
     * @param ordersPageQueryDTO
     * @return
     */
    @Override
    public PageResult pageQuery(OrdersPageQueryDTO ordersPageQueryDTO) {
        //1.获取当前用户id,并设置到订单查询参数中
        Long userId = BaseContext.getCurrentId();
        ordersPageQueryDTO.setUserId(userId);

        //2.开始分页查询
        PageHelper.startPage(ordersPageQueryDTO.getPage(),ordersPageQueryDTO.getPageSize());

        //3.分页查询订单基本信息
        Page<OrderVO> page = orderMapper.pageQuery(ordersPageQueryDTO);

        List<OrderVO> orderVOList = page.getResult();

        //4.为每一条订单查询其订单明细
        if(orderVOList != null && !orderVOList.isEmpty()){
            for (OrderVO orderVO : orderVOList) {
                List<OrderDetail> orderDetailList = orderDetailMapper.getByOrderId(orderVO.getId());
                orderVO.setOrderDetailList(orderDetailList);
            }
        }
        //5.封装VO返回结果
        return new PageResult(page.getTotal(),orderVOList);
    }

    /**
     * 查询订单详情
     * @param id
     * @return
     */
    @Override
    public OrderVO getById(Long id) {
        //1.根据id查询订单主表信息
        Orders orders = orderMapper.getById(id);
        if(orders == null){
            throw new OrderBusinessException(MessageConstant.ORDER_NOT_FOUND);
        }

        //2.查询该订单对应的菜品/套餐明细
        List<OrderDetail> orderDetailList = orderDetailMapper.getByOrderId(id);

        //3.将订单及明细封装到OrderVO中返回
        OrderVO orderVO = new OrderVO();
        BeanUtils.copyProperties(orders,orderVO);
        orderVO.setOrderDetailList(orderDetailList);

        return orderVO;

    }

    /**
     * 取消订单
     * @param id
     */
    @Override
    public void cancel(Long id) throws Exception {
        //1.根据id查询订单
        Orders ordersDB = orderMapper.getById(id);

        //2/校检订单是否存在
        if(ordersDB == null){
            throw new OrderBusinessException(MessageConstant.ORDER_NOT_FOUND);
        }

        //3.校检订单状态,只有待付款和待接单可以取消
        if(ordersDB.getStatus() > Orders.TO_BE_CONFIRMED){
            throw new OrderBusinessException(MessageConstant.ORDER_STATUS_ERROR);
        }

        Orders orders = new Orders();
        orders.setId(ordersDB.getId());
        orders.setStatus(Orders.CANCELLED);
        orders.setCancelReason("用户取消");
        orders.setCancelTime(LocalDateTime.now());

        //4.待接单状态下取消,订单已支付,需要退款
        if(ordersDB.getStatus().equals(Orders.TO_BE_CONFIRMED)){
            //调用微信支付退款接口(金额单位:元,工具类内部会转成分)
            weChatPayUtil.refund(
                    ordersDB.getNumber(),
                    ordersDB.getNumber(),
                    ordersDB.getAmount(),
                    ordersDB.getAmount());
            //支付状态修改为 退款
            orders.setPayStatus(Orders.REFUND);
        }
        //5.更新订单
        orderMapper.update(orders);
    }

    /**
     * 再来一单
     * @param id
     */
    @Override
    @Transactional
    public void repetition(Long id) {
        //1.查询当前用户id
        Long userId = BaseContext.getCurrentId();

        //2.根据id查询原订单的订单明细
        List<OrderDetail> orderDetailList = orderDetailMapper.getByOrderId(id);
        if(orderDetailList == null || orderDetailList.isEmpty()){
            throw new OrderBusinessException(MessageConstant.ORDER_NOT_FOUND);
        }

        //3.将订单明细对象转化为购物车对象
        List<ShoppingCart> shoppingCartList = orderDetailList.stream().map(orderDetail -> {
            ShoppingCart shoppingCart = new ShoppingCart();
            BeanUtils.copyProperties(orderDetail,shoppingCart,"id");
            shoppingCart.setUserId(userId);
            shoppingCart.setCreateTime(LocalDateTime.now());
            return shoppingCart;
        }).collect(Collectors.toList());

        //4.批量插入购物车数据
        shoppingCartMapper.insertBatch(shoppingCartList);
    }

    /**
     * 订单搜索(管理端)
     * @param ordersPageQueryDTO
     * @return
     */
    @Override
    public PageResult conditionSearch(OrdersPageQueryDTO ordersPageQueryDTO) {
        //1.开始分页查询
        PageHelper.startPage(ordersPageQueryDTO.getPage(),ordersPageQueryDTO.getPageSize());

        //2.分页查询订单基本信息
        Page<OrderVO> page = orderMapper.pageQuery(ordersPageQueryDTO);

        List<OrderVO> orderVOList = page.getResult();

        //3.为每一条订单查询其订单明细
        if(orderVOList != null && !orderVOList.isEmpty()){
            for (OrderVO orderVO : orderVOList) {
                List<OrderDetail> orderDetailList = orderDetailMapper.getByOrderId(orderVO.getId());
                orderVO.setOrderDetailList(orderDetailList);

                String orderDishes = orderDetailList.stream().map(od -> od.getName() + "*" + od.getNumber() + ";")
                        .collect(Collectors.joining());
                orderVO.setOrderDishes(orderDishes);
            }
        }

        //4.封装VO返回结果

        return new PageResult(page.getTotal(),orderVOList);
    }

    /**
     * 各个状态订单数量统计(管理端)
     * @return
     */
    @Override
    public OrderStatisticsVO statistics() {
        //1.根据状态分别查询订单数量
        Integer toBeConfirmed = orderMapper.countStatus(Orders.TO_BE_CONFIRMED); //待接单
        Integer confirmed = orderMapper.countStatus(Orders.CONFIRMED); //待派送
        Integer deliveryInProgress = orderMapper.countStatus(Orders.DELIVERY_IN_PROGRESS); //派送中

        //2.封装VO返回结果
        OrderStatisticsVO orderStatisticsVO = new OrderStatisticsVO();

        orderStatisticsVO.setToBeConfirmed(toBeConfirmed);
        orderStatisticsVO.setConfirmed(confirmed);
        orderStatisticsVO.setDeliveryInProgress(deliveryInProgress);


        return orderStatisticsVO;
    }

    /**
     * 接单(管理端)
     * @param ordersConfirmDTO
     */
    @Override
    public void confirm(OrdersConfirmDTO ordersConfirmDTO) {
        //1.校检订单是否存在而且状态为待接单状态
        Orders ordersDB = orderMapper.getById(ordersConfirmDTO.getId());
        if(ordersDB == null){
            throw new OrderBusinessException(MessageConstant.ORDER_NOT_FOUND);
        }
        if(!Orders.TO_BE_CONFIRMED.equals(ordersDB.getStatus())){
            throw new OrderBusinessException(MessageConstant.ORDER_STATUS_ERROR);
        }


        //2.更新订单状态为已接单
        Orders orders = Orders.builder()
                .id(ordersConfirmDTO.getId())
                .status(Orders.CONFIRMED) //已接单
                .build();

        orderMapper.update(orders);
    }

    /**
     * 拒单(管理端)
     * @param ordersRejectionDTO
     */
    @Override
    public void rejection(OrdersRejectionDTO ordersRejectionDTO) throws Exception {
        //1.根据id查询订单
        Orders ordersDB = orderMapper.getById(ordersRejectionDTO.getId());

        //2.订单必须存在而且状态为待接单(2)状态
        if(ordersDB == null){
            throw new OrderBusinessException(MessageConstant.ORDER_NOT_FOUND);
        }
        if(!Orders.TO_BE_CONFIRMED.equals(ordersDB.getStatus())) {
            throw new OrderBusinessException(MessageConstant.ORDER_STATUS_ERROR);
        }

        //3.订单已经支付,需要退款
        boolean paid = Orders.PAID.equals(ordersDB.getStatus());

        if(paid){
            //调用微信退款接口
            weChatPayUtil.refund(
                    ordersDB.getNumber(), //商户订单号
                    ordersDB.getNumber(), //商户退款单号
                    ordersDB.getAmount(), //退款金额
                    ordersDB.getAmount()  //原订单金额
            );
        }

        //4.更新订单状态,拒单原因,取消时间
        Orders orders = new Orders();
        orders.setId(ordersRejectionDTO.getId());
        orders.setStatus(Orders.CANCELLED); //已取消
        orders.setRejectionReason(ordersRejectionDTO.getRejectionReason());
        orders.setCancelTime(LocalDateTime.now());

        if(paid){
            orders.setStatus(Orders.PAID); //支付状态改为退款
        }

        orderMapper.update(orders);
    }

    /**
     * 取消订单(管理端)
     * @param ordersCancelDTO
     */
    @Override
    public void adminCancel(OrdersCancelDTO ordersCancelDTO) throws Exception {
        //1.根据id查询订单
        Orders ordersDB = orderMapper.getById(ordersCancelDTO.getId());

        if(ordersDB == null){
            throw new OrderBusinessException(MessageConstant.ORDER_NOT_FOUND);
        }

        //2.已完成、已取消的订单不能再取消
        if(!Orders.TO_BE_CONFIRMED.equals(ordersDB.getStatus())) {
            throw new OrderBusinessException(MessageConstant.ORDER_STATUS_ERROR);
        }

        //3.订单已经支付,需要退款
        boolean paid = Orders.PAID.equals(ordersDB.getStatus());
        if(paid){
            weChatPayUtil.refund(
                    ordersDB.getNumber(), //商户订单号
                    ordersDB.getNumber(), //商户退款单号
                    ordersDB.getAmount(), //退款金额
                    ordersDB.getAmount()  //原订单金额
            );
        }

        //4.更新订单状态,取消原因,取消时间
        Orders orders = new Orders();
        orders.setId(ordersCancelDTO.getId());
        orders.setStatus(Orders.CANCELLED); //已取消
        orders.setCancelReason(ordersCancelDTO.getCancelReason());

        orders.setCancelTime(LocalDateTime.now());

        if(paid){
            orders.setStatus(Orders.REFUND); //支付状态改为退款
        }

        orderMapper.update(orders);
    }

    /**
     * 配送订单(管理端)
     * @param id
     */
    @Override
    public void delivery(Long id) {
        //1.根据id查询订单
        Orders ordersDB = orderMapper.getById(id);
        if(ordersDB == null){
            throw new OrderBusinessException(MessageConstant.ORDER_NOT_FOUND);
        }
        if(!Orders.CONFIRMED.equals(ordersDB.getStatus())){
            throw new OrderBusinessException(MessageConstant.ORDER_STATUS_ERROR);
        }

        //2.更新订单状态为配送配送中
        Orders orders = new Orders();
        orders.setId(ordersDB.getId());
        orders.setStatus(Orders.DELIVERY_IN_PROGRESS);


        orderMapper.update(orders);
    }

    /**
     * 完成订单(管理端)
     * @param id
     */
    @Override
    public void complete(Long id) {
        //1.根据id查询订单
        Orders ordersDB = orderMapper.getById(id);
        if(ordersDB == null){
            throw new OrderBusinessException(MessageConstant.ORDER_NOT_FOUND);
        }
        if(!Orders.DELIVERY_IN_PROGRESS.equals(ordersDB.getStatus())){
            throw new OrderBusinessException(MessageConstant.ORDER_STATUS_ERROR);
        }

        //2.更新订单状态为已完成
        Orders orders = new Orders();
        orders.setId(ordersDB.getId());
        orders.setStatus(Orders.COMPLETED);
        orders.setDeliveryTime(LocalDateTime.now());

        orderMapper.update(orders);
    }

    /**
     * 订单支付(本地调试:点击支付直接支付成功,订单状态 1待付款 -> 2待接单)
     * @param ordersPaymentDTO
     */
    @Override
    public void paymentSuccess(OrdersPaymentDTO ordersPaymentDTO) {
        //1.查询订单(优先用订单id;前端未传id时按订单号兜底查询)
        Orders ordersDB = null;
        if (ordersPaymentDTO.getId() != null) {
            ordersDB = orderMapper.getById(ordersPaymentDTO.getId());
        } else if (ordersPaymentDTO.getOrderNumber() != null) {
            ordersDB = orderMapper.getByNumber(ordersPaymentDTO.getOrderNumber());
        }

        //2.校验订单是否存在
        if (ordersDB == null) {
            throw new OrderBusinessException(MessageConstant.ORDER_NOT_FOUND);
        }

        //3.已支付/已退款的订单不重复处理,直接返回成功
        if (!Orders.UN_PAID.equals(ordersDB.getPayStatus())) {
            log.info("订单{}无需重复支付,当前支付状态:{}", ordersDB.getNumber(), ordersDB.getPayStatus());
            return;
        }

        //4.直接置为支付成功
        Orders orders = new Orders();
        orders.setId(ordersDB.getId());
        orders.setStatus(Orders.TO_BE_CONFIRMED);   //待接单
        orders.setPayStatus(Orders.PAID);           //已支付
        orders.setPayMethod(ordersPaymentDTO.getPayMethod() == null ? 1 : ordersPaymentDTO.getPayMethod());
        orders.setCheckoutTime(LocalDateTime.now()); //结账时间

        orderMapper.update(orders);

        log.info("订单{}模拟支付成功,状态更新为待接单", ordersDB.getNumber());

        //5.通过WebSocket向商家端推送"来单提醒"
        //前端(layout/components/Navbar/index.vue)约定:type=1 播放 preview.mp3 并弹出"待接单"通知
        Map<String, Object> map = new HashMap<>();
        map.put("type", 1);                                        //1表示来单提醒 2表示客户催单
        map.put("orderId", ordersDB.getId());
        map.put("content", "订单号:" + ordersDB.getNumber());
        webSocketServer.sendToAllClient(JSON.toJSONString(map));
        log.info("已推送来单提醒: {}", JSON.toJSONString(map));
    }

    /**
     * 客户催单
     * @param id
     */
    @Override
    public void reminder(Long id) {
        //1.根据id查询订单
        Orders ordersDB = orderMapper.getById(id);

        //2.校验订单是否存在
        if(ordersDB == null){
            throw new OrderBusinessException(MessageConstant.ORDER_NOT_FOUND);
        }
        if(!Orders.TO_BE_CONFIRMED.equals(ordersDB.getStatus())){
            throw new OrderBusinessException(MessageConstant.ORDER_STATUS_ERROR);
        }

        Map map = new HashMap<>();
        map.put("type", 2);     //1表示来单提醒 2表示客户催单
        map.put("orderId",id);
        map.put("content", "订单号:" + ordersDB.getNumber());

        //3.通过WebSocket向商家端推送"客户催单"
        webSocketServer.sendToAllClient(JSON.toJSONString(map));
    }
}
