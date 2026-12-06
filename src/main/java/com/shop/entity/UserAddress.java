package com.shop.entity;

import lombok.Data;

/**
 * 用户收货地址实体，一个用户可保存多个地址，其中至多一个为默认地址。
 */
@Data
public class UserAddress {

    /** 主键 */
    private Long id;

    /** 所属用户 ID，由服务端从登录上下文注入，不接受前端传值 */
    private Long userId;

    /** 收货人姓名 */
    private String receiverName;

    /** 收货人电话 */
    private String receiverPhone;

    /** 详细收货地址 */
    private String receiverAddress;

    /** 地址标签，如 家 / 公司 / 学校，可为空 */
    private String tag;

    /** 是否默认地址：1 默认，0 非默认；同一用户至多一个 1 */
    private Integer isDefault;
}
