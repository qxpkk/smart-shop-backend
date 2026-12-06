package com.shop.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.math.BigDecimal;

/**
 * 新增或修改商品时使用的请求参数。
 */
@Data
public class ProductRequest {

    /** 商品名称。 */
    @NotBlank(message = "商品名称不能为空")
    @Size(max = 100, message = "商品名称最多 100 个字符")
    private String name;

    /** 商品描述，可为空。 */
    @Size(max = 2000, message = "商品描述最多 2000 个字符")
    private String description;

    /** 商品售价，必须大于零。 */
    @NotNull(message = "商品价格不能为空")
    @DecimalMin(value = "0.01", message = "商品价格必须大于 0")
    private BigDecimal price;

    /** 商品库存，不允许负数。 */
    @NotNull(message = "库存不能为空")
    @Min(value = 0, message = "库存不能小于 0")
    private Integer stock;

    /** 商品分类。 */
    @NotBlank(message = "商品分类不能为空")
    @Size(max = 50, message = "分类最多 50 个字符")
    private String category;

    /** 商品主图 URL。 */
    @Size(max = 500, message = "图片地址最多 500 个字符")
    private String imageUrl;

    /** 上架状态：1 上架，0 下架。 */
    @NotNull(message = "商品状态不能为空")
    @Min(0)
    @Max(1)
    private Integer status;
}
