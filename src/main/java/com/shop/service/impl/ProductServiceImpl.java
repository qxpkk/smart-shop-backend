package com.shop.service.impl;

import com.shop.common.BusinessException;
import com.shop.dto.ProductRequest;
import com.shop.entity.Product;
import com.shop.mapper.ProductMapper;
import com.shop.service.ProductService;
import com.shop.vo.PageResult;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * 商品业务实现。
 */
@Service
@RequiredArgsConstructor
public class ProductServiceImpl implements ProductService {

    private final ProductMapper productMapper;

    /** 计算 SQL 偏移量并返回总数与当前页数据。 */
    @Override
    public PageResult<Product> page(int page, int size, String name, String category, Integer status) {
        int offset = (page - 1) * size;
        long total = productMapper.count(name, category, status);
        List<Product> list = productMapper.selectPage(name, category, status, offset, size);
        return PageResult.of(total, list);
    }

    /** 查询详情，未找到时抛出 404 业务异常。 */
    @Override
    public Product detail(Long id) {
        Product product = productMapper.findById(id);
        if (product == null) {
            throw new BusinessException(404, "商品不存在");
        }
        return product;
    }

    /** 新增商品并在事务内返回完整详情。 */
    @Override
    @Transactional
    public Product create(ProductRequest request) {
        Product product = toEntity(request);
        productMapper.insert(product);
        return productMapper.findById(product.getId());
    }

    /** 确认商品存在后执行更新。 */
    @Override
    @Transactional
    public Product update(Long id, ProductRequest request) {
        detail(id);
        Product product = toEntity(request);
        product.setId(id);
        productMapper.update(product);
        return productMapper.findById(id);
    }

    /** 确认商品存在后执行删除。 */
    @Override
    @Transactional
    public void delete(Long id) {
        detail(id);
        productMapper.deleteById(id);
    }

    /** 将请求 DTO 转换为持久化实体。 */
    private Product toEntity(ProductRequest request) {
        Product product = new Product();
        product.setName(request.getName().trim());
        product.setDescription(request.getDescription());
        product.setPrice(request.getPrice());
        product.setStock(request.getStock());
        product.setCategory(request.getCategory().trim());
        product.setImageUrl(request.getImageUrl());
        product.setStatus(request.getStatus());
        return product;
    }
}
