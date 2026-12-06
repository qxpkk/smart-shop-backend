package com.shop.vo;

import lombok.Data;

import java.math.BigDecimal;

/**
 * 订单明细展示对象。
 */
@Data
public class OrderItemVO {

    /** 明细 ID。 */
    private Long id;

    /** 商品 ID，商品被删除后可能为空。 */
    private Long productId;

    /** 下单时商品名称快照。 */
    private String productName;

    /** 下单时商品图片快照。 */
    private String productImage;

    /** 下单时商品单价。 */
    private BigDecimal productPrice;

    /** 购买数量。 */
    private Integer quantity;

    /** 明细小计。 */
    private BigDecimal subtotal;
}
