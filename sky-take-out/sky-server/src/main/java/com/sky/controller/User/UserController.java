package com.sky.controller.User;

import com.sky.constant.JwtClaimsConstant;
import com.sky.dto.UserLoginDTO;
import com.sky.entity.User;
import com.sky.properties.JwtProperties;
import com.sky.result.Result;
import com.sky.service.UserService;
import com.sky.utils.JwtUtil;
import com.sky.vo.UserLoginVO;
import lombok.extern.slf4j.Slf4j;
import org.apache.ibatis.annotations.ResultMap;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.Map;
import java.util.stream.DoubleStream;

@RestController
@RequestMapping("/user/user")
/*C端用户接口
* */
@Slf4j
public class UserController {
    /*
    * 微信登录
    * */
    @Autowired
    private UserService userService;
    //获取jwt令牌的配置文件的值
    @Autowired
    private JwtProperties jwtProperties;
    @PostMapping("/login")
    public Result<UserLoginVO>  login(@RequestBody UserLoginDTO userLoginDTO){
        log.info("微信登录用户登录:{}",userLoginDTO.getCode());
        //微信登录
        User wxUser = userService.wxLogin(userLoginDTO);
        //对微信用户生成jwt令牌
        Map<String,Object> claims = new HashMap<>();
        //写用户登录的自定义信息
        claims.put(JwtClaimsConstant.USER_ID,wxUser.getId());
        String token = JwtUtil.createJWT(jwtProperties.getUserSecretKey(), jwtProperties.getUserTtl(), claims);
      UserLoginVO userLoginVO =  UserLoginVO.builder()
                .id(wxUser.getId())
                .openid(wxUser.getOpenid())
                .token(token)
              .build();
        return Result.success(userLoginVO);
    }
    /*
    * */

}
