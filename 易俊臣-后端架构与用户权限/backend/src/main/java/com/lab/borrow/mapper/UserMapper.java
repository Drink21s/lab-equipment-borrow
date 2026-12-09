package com.lab.borrow.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.lab.borrow.entity.User;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface UserMapper extends BaseMapper<User> {
}
