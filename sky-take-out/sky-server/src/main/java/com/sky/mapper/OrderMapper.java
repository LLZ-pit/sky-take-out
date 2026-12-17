package com.sky.mapper;

import com.sky.entity.Orders;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface OrderMapper {
    /*向订单表中插入数据
    * */

    public long insert(Orders order);
}
