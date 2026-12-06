package com.shop.aiTools;

import com.shop.entity.Product;
import com.shop.service.ProductService;
import com.shop.vo.PageResult;
import lombok.RequiredArgsConstructor;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class ProductTools {

    private final ProductService productService;

    @Tool(description = """
            按关键词/分类搜索商城内上架的商品（只返回 status=1 的在售商品）。只读操作。
            当用户问"有什么键盘""推荐个耳机""有没有 xx""某类商品有哪些"时，
            必须先调用此工具查询真实商品，只能推荐返回结果中的商品，
            禁止凭记忆编造商品名、价格、评分。查询结果为空就如实告知"商城里暂时没有这类商品"。
            """)
    public PageResult<Product> searchProducts(
            @ToolParam(description = "商品名称关键词，如 键盘、耳机，可为空", required = false) String name,
            @ToolParam(description = "商品分类，可为空", required = false) String category,
            @ToolParam(description = "页码，从 1 开始，默认 1") int page,
            @ToolParam(description = "每页条数，默认 10，最大 20") int size) {
        // 强制 status=1，只查在售商品，避免 AI 推荐下架商品
        return productService.page(page, Math.min(size, 20), name, category, 1);
    }

    @Tool(description = """
            查询单个商品的详情（价格、库存、描述等）。只读操作。
            当用户想了解某个具体商品、或准备下单前确认信息时调用。
            """)
    public Product productDetail(
            @ToolParam(description = "商品 ID（数字）") Long id) {
        Product product = productService.detail(id);
        if (product == null || product.getStatus() == null || product.getStatus() != 1) {
            return null;   // 下架/不存在，返回 null 让模型如实告知
        }
        return product;
    }
}
