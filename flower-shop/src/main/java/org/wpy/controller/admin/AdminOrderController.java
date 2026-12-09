package org.wpy.controller.admin;

import com.baomidou.mybatisplus.core.metadata.IPage;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import org.wpy.annotation.AdminLog;
import org.wpy.entity.Order;
import org.wpy.service.ExcelExportService;
import org.wpy.service.OrderService;
import org.wpy.util.Result;
import org.wpy.vo.OrderVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;

/**
 * 平台管理员：全量订单（/api/admin/order/**）
 */
@Tag(name = "管理端-全量订单", description = "平台查看全部订单与导出")
@RestController
@RequestMapping("/admin/order")
@RequiredArgsConstructor
public class AdminOrderController {

    private final OrderService orderService;
    private final ExcelExportService excelExportService;

    @Operation(summary = "全量订单分页")
    @GetMapping("/page")
    public Result<IPage<Order>> page(@RequestParam(defaultValue = "1") int page,
                                     @RequestParam(defaultValue = "10") int size,
                                     @RequestParam(required = false) String status,
                                     @RequestParam(required = false) String orderNo) {
        return Result.success(orderService.pageAll(page, size, status, orderNo));
    }

    @Operation(summary = "订单详情")
    @GetMapping("/{id}")
    public Result<OrderVO> detail(@PathVariable Long id) {
        return Result.success(orderService.detailForAdmin(id));
    }

    /** 订单导出 Excel（浏览器直接下载，返回文件流而非 JSON） */
    @AdminLog(module = "订单管理", action = "导出订单")
    @Operation(summary = "导出订单 Excel（文件流）")
    @GetMapping("/export")
    public void export(@RequestParam(required = false) String status,
                       @RequestParam(required = false) String orderNo,
                       jakarta.servlet.http.HttpServletResponse response) {
        excelExportService.exportAdminOrders(status, orderNo, response);
    }
}
