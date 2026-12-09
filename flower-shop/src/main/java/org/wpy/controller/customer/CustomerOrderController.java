package org.wpy.controller.customer;

import com.baomidou.mybatisplus.core.metadata.IPage;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import org.wpy.dto.OrderCreateDTO;
import org.wpy.entity.Order;
import org.wpy.service.OrderService;
import org.wpy.util.Result;
import org.wpy.vo.OrderVO;

import java.util.List;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;

/**
 * 顾客：订单（/api/customer/order/**）
 * 流程：下单 → 支付(模拟) → 商家发货 → 确认收货；待支付/待发货可取消
 */
@Tag(name = "顾客-订单", description = "下单 → 支付 → 发货 → 收货的顾客侧操作")
@RestController
@RequestMapping("/customer/order")
@RequiredArgsConstructor
public class CustomerOrderController {

    private final OrderService orderService;

    /** 下单（购物车结算或立即购买，跨店自动拆单，可能返回多个订单） */
    @Operation(summary = "创建订单（购物车结算或立即购买，跨店自动拆单）")
    @PostMapping("/create")
    public Result<List<OrderVO>> create(@RequestBody @Valid OrderCreateDTO dto) {
        return Result.success("下单成功", orderService.create(dto));
    }

    @Operation(summary = "我的订单分页")
    @GetMapping("/page")
    public Result<IPage<Order>> page(@RequestParam(defaultValue = "1") int page,
                                     @RequestParam(defaultValue = "10") int size,
                                     @RequestParam(required = false) String status) {
        return Result.success(orderService.pageByUser(page, size, status));
    }

    @Operation(summary = "订单详情")
    @GetMapping("/{id}")
    public Result<OrderVO> detail(@PathVariable Long id) {
        return Result.success(orderService.detailForUser(id));
    }

    /** 模拟支付：接入真实支付时替换为支付回调 */
    @Operation(summary = "模拟支付")
    @PutMapping("/{id}/pay")
    public Result<Void> pay(@PathVariable Long id) {
        orderService.pay(id);
        return Result.success("支付成功", null);
    }

    @Operation(summary = "取消订单（待支付 / 待发货）")
    @PutMapping("/{id}/cancel")
    public Result<Void> cancel(@PathVariable Long id) {
        orderService.cancel(id);
        return Result.success("订单已取消，库存已回滚", null);
    }

    @Operation(summary = "确认收货")
    @PutMapping("/{id}/confirm")
    public Result<Void> confirm(@PathVariable Long id) {
        orderService.confirm(id);
        return Result.success("已确认收货", null);
    }
}
