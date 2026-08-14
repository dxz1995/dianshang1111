package com.commerce.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.commerce.entity.Orders;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface OrdersMapper extends BaseMapper<Orders> {
}