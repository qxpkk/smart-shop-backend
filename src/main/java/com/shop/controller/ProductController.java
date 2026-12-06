package com.shop.controller;

import com.shop.common.Result;
import com.shop.common.AuthorizationUtils;
import com.shop.dto.ProductRequest;
import com.shop.entity.Product;
import com.shop.service.ProductService;
import com.shop.vo.PageResult;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import lombok.RequiredArgsConstructor;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * 商品 RESTful 接口。
 */
@Validated
@RestController
@RequestMapping("/api/products")
@RequiredArgsConstructor
public class ProductController {

    private final ProductService productService;

    /** 分页查询商品，支持名称模糊、分类和状态筛选。 */
    @GetMapping
    public Result<PageResult<Product>> page(
            @RequestParam(defaultValue = "1") @Min(1) int page,
            @RequestParam(defaultValue = "10") @Min(1) @Max(100) int size,
            @RequestParam(required = false) String name,
            @RequestParam(required = false) String category,
            @RequestParam(required = false) Integer status) {
        return Result.success(productService.page(page, size, name, category, status));
    }

    /** 查询单个商品详情。 */
    @GetMapping("/{id}")
    public Result<Product> detail(@PathVariable Long id) {
        return Result.success(productService.detail(id));
    }

    /** 新增商品。 */
    @PostMapping
    public Result<Product> create(@Valid @RequestBody ProductRequest request) {
        AuthorizationUtils.requireAdmin("新增商品");
        return Result.success(productService.create(request));
    }

    /** 修改指定商品。 */
    @PutMapping("/{id}")
    public Result<Product> update(@PathVariable Long id,
                                  @Valid @RequestBody ProductRequest request) {
        AuthorizationUtils.requireAdmin("修改商品");
        return Result.success(productService.update(id, request));
    }

    /** 删除指定商品。 */
    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        AuthorizationUtils.requireAdmin("删除商品");
        productService.delete(id);
        return Result.success();
    }
}
