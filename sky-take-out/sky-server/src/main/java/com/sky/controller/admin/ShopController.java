package com.sky.controller.admin;

import com.sky.result.Result;
import io.swagger.v3.oas.models.security.SecurityScheme;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/admin/shop")
@Slf4j
public class ShopController {
@Autowired
private RedisTemplate redisTemplate;
    @PutMapping("/{status}")
    public Result setStatus(@PathVariable Integer status){
        log.info("设置店铺的营业状态{}",status);
        redisTemplate.opsForValue().set("SHOP_STATUS",status);

        return Result.success();

    }
    @GetMapping("/status")
    public Result<Integer> getStatus(){
        Integer shopStatus = (Integer) redisTemplate.opsForValue().get("SHOP_STATUS");
        log.info("获取当前店铺的营业状态为 :{}",
                Integer.valueOf(1).equals(shopStatus) ? "营业中" : "打烊中");
        return Result.success(shopStatus);
    }


}
