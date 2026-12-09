package org.wpy.controller.merchant;

import com.baomidou.mybatisplus.core.metadata.IPage;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import org.wpy.entity.Order;
import org.wpy.service.ExcelExportService;
import org.wpy.service.OrderService;
import org.wpy.util.Result;
import org.wpy.vo.OrderVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;

/**
 * 商家：订单管理（/api/merchant/order/**）
 * 只能看到并操作包含本店商品的订单
 */
@Tag(name = "商家-订单管理", description = "仅能看到并操作含本店商品的订单")
@RestController
@RequestMapping("/merchant/order")
@RequiredArgsConstructor
public class MerchantOrderController {

    private final OrderService orderService;
    private final ExcelExportService excelExportService;

    @Operation(summary = "本店订单分页")
    @GetMapping("/page")
    public Result<IPage<Order>> page(@RequestParam(defaultValue = "1") int page,
                                     @RequestParam(defaultValue = "10") int size,
                                     @RequestParam(required = false) String status) {
        return Result.success(orderService.pageByMerchant(page, size, status));
    }

    @Operation(summary = "订单详情")
    @GetMapping("/{id}")
    public Result<OrderVO> detail(@PathVariable Long id) {
        return Result.success(orderService.detailForMerchant(id));
    }

    /** 发货（仅 PAID 状态可发货） */
    @Operation(summary = "发货（仅已支付订单）")
    @PutMapping("/{id}/ship")
    public Result<Void> ship(@PathVariable Long id) {
        orderService.ship(id);
        return Result.success("已发货", null);
    }

    /** 本店订单导出 Excel（按明细行拍平，返回文件流） */
    @Operation(summary = "导出订单 Excel（按明细拍平）")
    @GetMapping("/export")
    public void export(@RequestParam(required = false) String status,
                       jakarta.servlet.http.HttpServletResponse response) {
        excelExportService.exportMerchantOrders(status, response);
    }
}
