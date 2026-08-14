package com.commerce.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.commerce.entity.Product;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface ProductMapper extends BaseMapper<Product> {
}