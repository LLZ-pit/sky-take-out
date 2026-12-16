package com.sky.controller.User;

import com.sky.constant.StatusConstant;
import com.sky.entity.Dish;
import com.sky.result.Result;
import com.sky.service.DishService;
import com.sky.vo.DishVO;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import java.util.List;

@RestController("userDishController")
@RequestMapping("/user/dish")
@Slf4j
@Api(tags = "C端-菜品浏览接口")
public class DishController {
    @Autowired
    private DishService dishService;
    //注入redis的的对象
    @Autowired
    private RedisTemplate redisTemplate;

    /**
     * 根据分类id查询菜品
     *
     * @param categoryId
     * @return
     */
    @GetMapping("/list")
    @ApiOperation("根据分类id查询菜品")
    public Result<List<DishVO>> list(Long categoryId) {
        //构造redis中key规则dish_分类id
        String key = "dish_"+categoryId;
        //插叙redis中是否存在菜品数据
        List<DishVO> list= (List<DishVO> )redisTemplate.opsForValue().get(key);
        if(list!=null && list.size()>0){
            //说明数据存在直接返回不用查询数据库
            return Result.success(list);

        }

    //如果存在直接返回无需插叙数据库

        //不存在查询数据库放在Redis中

        Dish dish = new Dish();
        dish.setCategoryId(categoryId);
        dish.setStatus(StatusConstant.ENABLE);//查询起售中的菜品

          list = dishService.listWithFlavor(dish);
          //把数据放在Redis中
        redisTemplate.opsForValue().set(key,list);

        return Result.success(list);
    }

}
