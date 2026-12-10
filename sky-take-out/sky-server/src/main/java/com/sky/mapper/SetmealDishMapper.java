package com.sky.mapper;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper//表示把这个类交给ioc进行管理成为bean对象
public interface SetmealDishMapper {
    /*
    * 根据菜品id 来查套餐id
    * */

    List<Long> getSetmealDishIdsByDishId(List<Long> ids);

}
