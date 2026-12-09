package org.wpy.service.impl;

import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.streaming.SXSSFWorkbook;
import org.springframework.stereotype.Service;
import org.wpy.constant.OrderStatusEnum;
import org.wpy.entity.Order;
import org.wpy.exception.BusinessException;
import org.wpy.mapper.OrderMapper;
import org.wpy.mapper.ProductSpuMapper;
import org.wpy.service.ExcelExportService;
import org.wpy.util.SecurityUtils;
import org.wpy.vo.OrderExportRowVO;
import org.wpy.vo.ProductExportVO;

import java.io.IOException;
import java.math.BigDecimal;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

/**
 * Excel 导出：POI 的 SXSSF 只在内存保留 100 行，写出时流式落盘，
 * 订单量大也不会把服务端内存撑爆。所有金额列统一两位小数。
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class ExcelExportServiceImpl implements ExcelExportService {

    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
    private static final DateTimeFormatter FILE_SUFFIX_FORMATTER = DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss");

    private final OrderMapper orderMapper;
    private final ProductSpuMapper productSpuMapper;

    @Override
    public void exportAdminOrders(String status, String orderNo, HttpServletResponse response) {
        String statusParam = (status == null || status.isBlank()) ? null : status.trim();
        String orderNoParam = (orderNo == null || orderNo.isBlank()) ? null : orderNo.trim();
        List<Order> orders = orderMapper.selectListForExport(statusParam, orderNoParam);

        List<Object[]> rows = new ArrayList<>(orders.size());
        for (Order order : orders) {
            rows.add(new Object[]{
                    order.getOrderNo(),
                    format(order.getCreateTime()),
                    statusDesc(order.getStatus()),
                    order.getTotalAmount(),
                    order.getReceiverName(),
                    order.getReceiverPhone(),
                    order.getReceiverAddress(),
                    format(order.getPayTime()),
                    format(order.getShipTime()),
                    format(order.getFinishTime()),
                    format(order.getCancelTime())
            });
        }

        String[] headers = {"订单号", "下单时间", "订单状态", "订单金额", "收货人", "收货电话", "收货地址",
                "支付时间", "发货时间", "完成时间", "取消时间"};
        int[] widths = {22, 20, 10, 12, 12, 15, 40, 20, 20, 20, 20};
        write(response, "平台订单_" + LocalDateTime.now().format(FILE_SUFFIX_FORMATTER) + ".xlsx",
                "订单列表", headers, widths, rows);
        log.info("管理员导出订单 {} 条", rows.size());
    }

    @Override
    public void exportMerchantOrders(String status, HttpServletResponse response) {
        Long merchantId = SecurityUtils.currentMerchantId();
        String statusParam = (status == null || status.isBlank()) ? null : status.trim();
        List<OrderExportRowVO> list = orderMapper.selectExportRowsByMerchant(merchantId, statusParam);

        List<Object[]> rows = new ArrayList<>(list.size());
        for (OrderExportRowVO r : list) {
            rows.add(new Object[]{
                    r.getOrderNo(),
                    r.getCreateTime(),
                    statusDesc(r.getStatusDesc()),
                    r.getSpuName(),
                    r.getSpecName(),
                    r.getPrice(),
                    r.getCount(),
                    r.getSubtotal(),
                    r.getReceiverName(),
                    r.getReceiverPhone(),
                    r.getReceiverAddress()
            });
        }

        String[] headers = {"订单号", "下单时间", "订单状态", "商品", "规格", "单价", "数量", "小计",
                "收货人", "收货电话", "收货地址"};
        int[] widths = {22, 20, 10, 26, 16, 10, 8, 10, 12, 15, 40};
        write(response, "本店订单_" + LocalDateTime.now().format(FILE_SUFFIX_FORMATTER) + ".xlsx",
                "订单明细", headers, widths, rows);
        log.info("商家 {} 导出订单明细 {} 行", merchantId, rows.size());
    }

    @Override
    public void exportMerchantProducts(String keyword, Integer status, HttpServletResponse response) {
        Long merchantId = SecurityUtils.currentMerchantId();
        String keywordParam = (keyword == null || keyword.isBlank()) ? null : keyword.trim();
        List<ProductExportVO> list = productSpuMapper.selectExportByMerchant(merchantId, keywordParam, status);

        List<Object[]> rows = new ArrayList<>(list.size());
        for (ProductExportVO p : list) {
            rows.add(new Object[]{
                    p.getId(),
                    p.getName(),
                    p.getCategoryName(),
                    p.getSkuCount(),
                    p.getMinPrice(),
                    p.getMaxPrice(),
                    p.getTotalStock(),
                    p.getStatus() != null && p.getStatus() == 1 ? "上架中" : "已下架",
                    p.getCreateTime()
            });
        }

        String[] headers = {"商品ID", "商品名称", "分类", "规格数", "最低价", "最高价", "总库存", "状态", "创建时间"};
        int[] widths = {10, 30, 16, 10, 12, 12, 12, 10, 20};
        write(response, "本店商品_" + LocalDateTime.now().format(FILE_SUFFIX_FORMATTER) + ".xlsx",
                "商品列表", headers, widths, rows);
        log.info("商家 {} 导出商品 {} 条", merchantId, rows.size());
    }

    // ================= 内部方法 =================

    private void write(HttpServletResponse response, String fileName, String sheetName,
                       String[] headers, int[] widths, List<Object[]> rows) {
        // 流式写出：内存里只保留 100 行，其余落到临时文件
        try (SXSSFWorkbook workbook = new SXSSFWorkbook(100)) {
            workbook.setCompressTempFiles(true);
            Sheet sheet = workbook.createSheet(sheetName);

            CellStyle headerStyle = buildHeaderStyle(workbook);
            CellStyle moneyStyle = buildMoneyStyle(workbook);

            Row headerRow = sheet.createRow(0);
            headerRow.setHeightInPoints(22);
            for (int i = 0; i < headers.length; i++) {
                Cell cell = headerRow.createCell(i);
                cell.setCellValue(headers[i]);
                cell.setCellStyle(headerStyle);
            }
            sheet.createFreezePane(0, 1);

            int rowIndex = 1;
            for (Object[] data : rows) {
                Row row = sheet.createRow(rowIndex++);
                for (int c = 0; c < data.length; c++) {
                    Cell cell = row.createCell(c);
                    Object value = data[c];
                    if (value == null) {
                        cell.setCellValue("");
                    } else if (value instanceof BigDecimal bd) {
                        cell.setCellValue(bd.doubleValue());
                        cell.setCellStyle(moneyStyle);
                    } else if (value instanceof Number number) {
                        cell.setCellValue(number.doubleValue());
                    } else {
                        cell.setCellValue(String.valueOf(value));
                    }
                }
            }

            for (int i = 0; i < widths.length; i++) {
                sheet.setColumnWidth(i, widths[i] * 256);
            }

            response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
            response.setCharacterEncoding(StandardCharsets.UTF_8.name());
            String encoded = URLEncoder.encode(fileName, StandardCharsets.UTF_8).replace("+", "%20");
            response.setHeader("Content-Disposition", "attachment; filename*=UTF-8''" + encoded);
            response.setHeader("Access-Control-Expose-Headers", "Content-Disposition");
            workbook.write(response.getOutputStream());
            response.flushBuffer();
        } catch (IOException e) {
            // 此时响应头多半已发出，无法再返回 JSON 错误体，只能记日志
            log.error("Excel 导出失败", e);
            throw new BusinessException(500, "导出失败，请稍后重试");
        }
    }

    private CellStyle buildHeaderStyle(Workbook workbook) {
        CellStyle style = workbook.createCellStyle();
        Font font = workbook.createFont();
        font.setBold(true);
        font.setFontHeightInPoints((short) 11);
        style.setFont(font);
        style.setAlignment(HorizontalAlignment.CENTER);
        style.setVerticalAlignment(VerticalAlignment.CENTER);
        style.setFillForegroundColor(IndexedColors.GREY_25_PERCENT.getIndex());
        style.setFillPattern(FillPatternType.SOLID_FOREGROUND);
        style.setBorderTop(BorderStyle.THIN);
        style.setBorderBottom(BorderStyle.THIN);
        style.setBorderLeft(BorderStyle.THIN);
        style.setBorderRight(BorderStyle.THIN);
        return style;
    }

    private CellStyle buildMoneyStyle(Workbook workbook) {
        CellStyle style = workbook.createCellStyle();
        DataFormat format = workbook.createDataFormat();
        style.setDataFormat(format.getFormat("0.00"));
        return style;
    }

    private String statusDesc(String status) {
        OrderStatusEnum statusEnum = OrderStatusEnum.of(status);
        return statusEnum == null ? status : statusEnum.getDesc();
    }

    private String format(LocalDateTime time) {
        return time == null ? "" : time.format(DATE_FORMATTER);
    }
}
