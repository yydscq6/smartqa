package com.smartqa.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.smartqa.entity.PromptTemplate;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface PromptTemplateMapper extends BaseMapper<PromptTemplate> {
}