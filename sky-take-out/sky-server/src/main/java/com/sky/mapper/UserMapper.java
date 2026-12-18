package com.sky.mapper;

import com.sky.entity.User;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.util.Map;

@Mapper
public interface UserMapper {
      @Select("select * from sky_take_out.user where openid=#{openid}")
     User getByOpenId(String openid);

    @Select("select * from sky_take_out.user where id = #{id}")
    User getById(Long id);

    /*
    * 插入数据
    * */
    void insert(User user);
    /*
    * 根据动态条件来统计用户手数量
    * */
    Integer countByMap(Map map);


}
