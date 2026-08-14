package com.commerce.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("support")
public class Support {
    @TableId(type = IdType.AUTO)
    private Long id;

    private String sessionId;

    private Integer senderType;
    private Long senderId;

    private String content;

    private Integer readStatus;
    private LocalDateTime createTime;
}