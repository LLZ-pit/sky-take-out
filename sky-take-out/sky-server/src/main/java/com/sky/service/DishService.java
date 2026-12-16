package com.sky.service;

import com.sky.dto.DishDTO;
import com.sky.dto.DishPageQueryDTO;
import com.sky.entity.Dish;
import com.sky.result.PageResult;
import com.sky.vo.DishVO;
import org.springframework.stereotype.Service;

import java.util.List;

/*
*
* 新加菜品功能的实现
* */
public interface DishService {
  public  void saveWitherFlavor(DishDTO dishDTO);

/*菜品的分页查询
* */
  PageResult pageQueryDTO(DishPageQueryDTO dishPageQueryDTO);

/*根据id来查询菜品
* */
  void deleteById(List<Long> ids);
/*
* 根据id来查数据和对应的口味
* */
  DishVO getByIdWithFlavor(Long id);

/*根据iD修改菜品的基本信息和口味信息
* */
  void updateWithFlavor(DishDTO dishDTO);

  /**
   * 根据分类id查询菜品
   * @param categoryId
   * @return
   */
  List<Dish> list(Long categoryId);

  /**
   * 条件查询菜品和口味
   * @param dish
   * @return
   */
  List<DishVO> listWithFlavor(Dish dish);

}
