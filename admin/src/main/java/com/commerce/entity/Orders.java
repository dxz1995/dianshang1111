package com.commerce.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@TableName("orders")
public class Orders {
    @TableId(type = IdType.AUTO)
    private Long id;

    private String orderNo;

    private Long productId;

    private Integer num;

    private BigDecimal totalPrice;

    private Integer orderStatus;

    private String receiverName;
    private String receiverPhone;
    private String receiverAddress;

    private String logisticsNo;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
}