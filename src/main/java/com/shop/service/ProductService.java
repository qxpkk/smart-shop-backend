package com.shop.service;

import com.shop.dto.ProductRequest;
import com.shop.entity.Product;
import com.shop.vo.PageResult;

/**
 * 商品业务服务。
 */
public interface ProductService {

    /** 按名称、分类和状态分页查询商品。 */
    PageResult<Product> page(int page, int size, String name, String category, Integer status);

    /** 获取商品详情，不存在时抛出业务异常。 */
    Product detail(Long id);

    /** 新增商品。 */
    Product create(ProductRequest request);

    /** 修改指定商品。 */
    Product update(Long id, ProductRequest request);

    /** 删除指定商品。 */
    void delete(Long id);
}
