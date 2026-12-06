package com.shop.entity;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 商品实体，对应数据库 product 表。
 */
@Data
public class Product {

    /** 商品主键。 */
    private Long id;

    /** 商品名称。 */
    private String name;

    /** 商品详情描述。 */
    private String description;

    /** 当前售价。 */
    private BigDecimal price;

    /** 可售库存数量。 */
    private Integer stock;

    /** 商品分类。 */
    private String category;

    /** 商品主图地址。 */
    private String imageUrl;

    /** 上架状态：1 上架，0 下架。 */
    private Integer status;

    /** 创建时间。 */
    private LocalDateTime createTime;

    /** 最后更新时间。 */
    private LocalDateTime updateTime;
}
