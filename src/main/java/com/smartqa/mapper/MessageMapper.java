package com.smartqa.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.smartqa.entity.Message;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface MessageMapper extends BaseMapper<Message> {
}
