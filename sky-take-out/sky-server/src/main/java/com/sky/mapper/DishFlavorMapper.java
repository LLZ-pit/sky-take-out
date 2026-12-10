package com.sky.mapper;

import com.sky.entity.DishFlavor;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface DishFlavorMapper {
/*
*
* 批量插入的口味数据
* */
    void insertBatch(List<DishFlavor> flavors);

    /*
    * 根据菜品的id来删除对应的口味
    * */
    @Delete("delete from sky_take_out.dish_flavor where dish_id =#{id}")
    void deleteByDishId(Long id);

/*
* 根据菜品id来批量删除口味
* */
    void deleteByDishIds(List<Long> ids);


    /*根据dishID来查口味
* */
    @Select("select * from sky_take_out.dish_flavor where dish_id = #{id}")
    List<DishFlavor> getByDishId(Long id);

}
