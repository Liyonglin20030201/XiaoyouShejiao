package com.xiaoyou.social.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.xiaoyou.social.entity.Post;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface PostMapper extends BaseMapper<Post> {
}
