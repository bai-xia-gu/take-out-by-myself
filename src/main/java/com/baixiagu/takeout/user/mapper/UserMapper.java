package com.baixiagu.takeout.user.mapper;

import com.baixiagu.takeout.user.entity.User;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

/**
 * user 表
 */
@Mapper
public interface UserMapper {
    User selectByOpenid(@Param("openid") String openid);

    int insert(User user);
}
