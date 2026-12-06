package com.shop.entity;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 订单明细实体，对应数据库 order_item 表。
 */
@Data
public class OrderItem {

    /** 明细主键。 */
    private Long id;

    /** 所属订单 ID。 */
    private Long orderId;

    /** 商品 ID；商品删除后可为空。 */
    private Long productId;

    /** 下单时的商品名称快照。 */
    private String productName;

    /** 下单时的商品图片快照。 */
    private String productImage;

    /** 下单时的商品单价快照。 */
    private BigDecimal productPrice;

    /** 购买数量。 */
    private Integer quantity;

    /** 该明细的小计金额。 */
    private BigDecimal subtotal;

    /** 明细创建时间。 */
    private LocalDateTime createTime;
}
