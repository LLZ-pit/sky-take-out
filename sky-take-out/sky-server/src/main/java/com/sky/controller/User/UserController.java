package com.sky.controller.User;

import com.sky.result.Result;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/user/shop")
@Slf4j
public class UserController {
    //获取redis中的数据:status;
    @Autowired
    private RedisTemplate redisTemplate;
    @GetMapping
    public Result<Integer> getShopStatus(){
        Integer shopStatus =(Integer) redisTemplate.opsForValue().get("shopStatus");
        log.info("当前的店铺的营业状态是:{}",shopStatus ==1 ? "营业中":"打烊了");
        return Result.success(shopStatus);
    }
}
