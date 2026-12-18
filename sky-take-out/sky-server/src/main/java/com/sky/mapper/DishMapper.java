package com.sky.mapper;

import com.github.pagehelper.Page;
import com.sky.annotation.AutoFill;
import com.sky.dto.DishPageQueryDTO;
import com.sky.entity.Dish;
import com.sky.enumeration.OperationType;
import com.sky.vo.DishVO;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.util.List;
import java.util.Map;

@Mapper
public interface DishMapper {

    /**
     * 根据分类id查询菜品数量
     * @param categoryId
     * @return
     */
    @Select("select count(id) from dish where category_id = #{categoryId}")
    Integer countByCategoryId(Long categoryId);
/*
*
* 插入菜品的
* */
    @AutoFill(value = OperationType.INSERT)
    void insert(Dish dish);
    /*
    * 菜品的分页查询
    * */
    Page<DishVO> pageQuery(DishPageQueryDTO dishPageQueryDTO);

    /*根据id来查询dish的菜品信息
    * */
    @Select("select * from sky_take_out.dish where id =#{id}")
    Dish getById(Long id);
/*根据菜品id 来删除菜品
* */
    @Delete("delete from  sky_take_out.dish where id=#{id}")
    void deleteById(Long id);

    void deleteByIds(List<Long> ids);
/*
* 根据id修改菜品
* */
    @AutoFill(value = OperationType.UPDATE)//用自动填充
    void updateWithFlavor(Dish dish);

    /**
     * 动态条件查询菜品
     * @param dish
     * @return
     */
    List<Dish> list(Dish dish);

    /**
     * 根据套餐id查询菜品
     * @param setmealId
     * @return
     */
    @Select("select a.* from dish a left join setmeal_dish b on a.id = b.dish_id where b.setmeal_id = #{setmealId}")
    List<Dish> getBySetmealId(Long setmealId);

    /**
     * 根据条件统计菜品数量
     * @param map
     * @return
     */
    Integer countByMap(Map map);

}
