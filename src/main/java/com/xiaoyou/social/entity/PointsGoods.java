package com.xiaoyou.social.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@TableName("points_goods")
public class PointsGoods implements Serializable {
    private static final long serialVersionUID = 1L;

    @TableId(type = IdType.AUTO)
    private Long id;

    private String name;

    private String description;

    private String image;

    private String images;

    private Integer pointsPrice;

    private BigDecimal originalPrice;

    private Integer stock;

    private Integer soldCount;

    private Integer exchangeLimit;

    private Integer category;

    private String rewardType;

    private String rewardValue;

    private Integer sort;

    private Integer status;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createdAt;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updatedAt;

    @TableLogic
    private Integer deleted;

    @TableField(exist = false)
    private Boolean canExchange;

    @TableField(exist = false)
    private Integer userExchangeCount;
}
