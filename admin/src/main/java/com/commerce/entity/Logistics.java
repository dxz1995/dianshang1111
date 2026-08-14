package com.commerce.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("logistics")
public class Logistics {
    @TableId(type = IdType.AUTO)
    private Long id;

    private Long orderId;

    private String logisticsNo;

    private String company;

    private Integer logisticsStatus;

    private String location;

    private String errorRemark;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
}



