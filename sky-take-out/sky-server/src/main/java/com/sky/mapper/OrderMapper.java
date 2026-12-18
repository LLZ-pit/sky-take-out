package com.sky.mapper;

import com.github.pagehelper.Page;
import com.sky.dto.GoodsSalesDTO;
import com.sky.dto.OrdersPageQueryDTO;
import com.sky.entity.Orders;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.time.LocalDateTime;
import java.util.Date;
import java.util.List;
import java.util.Map;

@Mapper
public interface OrderMapper {
    /*向订单表中插入数据
    * */

    public long insert(Orders order);

    /**
     * 条件分页查询订单，按下单时间倒序
     */
    Page<Orders> pageQuery(OrdersPageQueryDTO ordersPageQueryDTO);

    /**
     * 动态更新订单
     */
    void update(Orders orders);

    /**
     * 根据订单 id 查询订单
     */
    @Select("select * from sky_take_out.orders where id = #{id}")
    Orders getById(Long id);

    /**
     * 根据订单号查询订单
     */
    @Select("select * from sky_take_out.orders where number = #{orderNumber}")
    Orders getByNumber(String orderNumber);

    /**
     * 根据订单号和用户 id 查询订单
     */
    @Select("select * from sky_take_out.orders where number = #{orderNumber} and user_id = #{userId}")
    Orders getByNumberAndUserId(@Param("orderNumber") String orderNumber, @Param("userId") Long userId);

    /**
     * 根据订单状态统计订单数量
     */
    @Select("select count(id) from sky_take_out.orders where status = #{status}")
    Integer countStatus(Integer status);
    /*
    * 查询超时的订单
    * */
    @Select("select * from sky_take_out.orders where status=#{status} and order_time < #{ordertime}")
    List<Orders> getBystatusAndOrderTimeLT(Integer status, LocalDateTime ordertime);

    /*查询当天的营业额
    * */

    Double sumByMap(Map map);
    /*
    * 查询每一天的订单总数
    * */
    Integer countByMap(Map map);
    /*进行销量统计指定区间内的销量前十的菜
    * */
    List<GoodsSalesDTO> getSalesTop10(LocalDateTime begin ,LocalDateTime end);
}
