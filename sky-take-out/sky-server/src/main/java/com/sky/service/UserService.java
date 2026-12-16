package com.sky.service;

import com.sky.dto.UserLoginDTO;
import com.sky.entity.User;
import org.apache.ibatis.annotations.Mapper;


public interface UserService {
    /*
    * 微信登录功能
    * */
    User wxLogin(UserLoginDTO userLoginDTO);

}

