package com.xiaoyou.social.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.xiaoyou.social.entity.User;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface UserMapper extends BaseMapper<User> {
}
