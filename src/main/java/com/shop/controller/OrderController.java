package com.shop.controller;

import com.shop.common.AuthorizationUtils;
import com.shop.common.Result;
import com.shop.common.UserContext;
import com.shop.dto.OrderCreateRequest;
import com.shop.dto.OrderStatusRequest;
import com.shop.service.OrderService;
import com.shop.vo.OrderVO;
import com.shop.vo.PageResult;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import lombok.RequiredArgsConstructor;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * 订单接口：用户购买、查询、取消，以及管理员订单管理。
 */
@Validated
@RestController
@RequestMapping("/api/orders")
@RequiredArgsConstructor
public class OrderController {

    private final OrderService orderService;

    /** 当前用户购买商品并创建订单。 */
    @PostMapping
    public Result<OrderVO> create(@Valid @RequestBody OrderCreateRequest request) {
        return Result.success(orderService.create(UserContext.getUserId(), request));
    }

    /** 当前用户分页查询自己的订单。 */
    @GetMapping
    public Result<PageResult<OrderVO>> page(
            @RequestParam(defaultValue = "1") @Min(1) int page,
            @RequestParam(defaultValue = "10") @Min(1) @Max(50) int size,
            @RequestParam(required = false) String status) {
        return Result.success(orderService.pageForUser(
                UserContext.getUserId(), page, size, status));
    }

    /** 管理员分页查询全部用户订单。 */
    @GetMapping("/admin")
    public Result<PageResult<OrderVO>> adminPage(
            @RequestParam(defaultValue = "1") @Min(1) int page,
            @RequestParam(defaultValue = "10") @Min(1) @Max(50) int size,
            @RequestParam(required = false) String status) {
        AuthorizationUtils.requireAdmin("查看全部订单");
        return Result.success(orderService.pageAll(page, size, status));
    }

    /** 当前用户查询自己的订单详情。 */
    @GetMapping("/{id}")
    public Result<OrderVO> detail(@PathVariable Long id) {
        return Result.success(orderService.detailForUser(UserContext.getUserId(), id));
    }

    /** 当前用户取消尚未发货的订单。 */
    @PostMapping("/{id}/cancel")
    public Result<Void> cancel(@PathVariable Long id) {
        orderService.cancel(UserContext.getUserId(), id);
        return Result.success();
    }

    /** 管理员将订单标记为已发货或已完成。 */
    @PutMapping("/{id}/status")
    public Result<Void> updateStatus(@PathVariable Long id,
                                     @Valid @RequestBody OrderStatusRequest request) {
        AuthorizationUtils.requireAdmin("修改订单状态");
        orderService.updateStatus(id, request.getStatus());
        return Result.success();
    }
}
