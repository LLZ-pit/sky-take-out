package com.sky.service;

import com.sky.dto.DishDTO;
import com.sky.dto.DishPageQueryDTO;
import com.sky.result.PageResult;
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
}
