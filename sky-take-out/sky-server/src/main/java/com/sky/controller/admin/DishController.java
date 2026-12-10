package com.sky.controller.admin;

import com.sky.dto.DishDTO;
import com.sky.dto.DishPageQueryDTO;
import com.sky.entity.Dish;
import com.sky.entity.DishFlavor;
import com.sky.result.PageResult;
import com.sky.result.Result;
import com.sky.service.DishService;
import com.sky.vo.DishVO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/*
*
* 菜品管理
* */
@RestController
@RequestMapping("/admin/dish")
@Slf4j
public class DishController {
    @Autowired
    private DishService dishService;

@PostMapping
    public Result save(@RequestBody DishDTO dishDTO) {
    log.info("新增菜品");
    dishService.saveWitherFlavor(dishDTO);
    return Result.success();
    }
    /*
    * 菜品的分页查询
    * */
    @GetMapping("/page")
    public Result<PageResult> page(DishPageQueryDTO dishPageQueryDTO)
    {
        log.info("菜品分页查询");
       PageResult pageResult =  dishService.pageQueryDTO(dishPageQueryDTO);
     return Result.success(pageResult);
    }
    /*删除菜品的功能 可以删产出多个菜品 也可以删除1 不能删除启用的，存在于套餐中，删除完菜品相应的口味也要删掉
    * */
    @DeleteMapping
    public Result deleteById(@RequestParam List<Long> ids){
        log.info("菜品的批量删除");
        dishService.deleteById(ids);
        return Result.success();
    }
   /*
   根据id来查询菜品@PathVariable的作用是将路径中的id和输入相关联
    */
    @GetMapping("/{id}")
    public Result<DishVO> getById(@PathVariable Long id){
        log.info("根据id来查询菜品");
        DishVO dishVO = dishService.getByIdWithFlavor(id);
        return Result.success(dishVO);

    }
    /*
    * 修改菜品
    * */
    @PutMapping
    public Result update(@RequestBody DishDTO dishDTO){
        log.info("修改菜品");
        dishService.updateWithFlavor(dishDTO);


        return Result.success();
    }


}
