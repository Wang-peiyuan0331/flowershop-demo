package org.wpy.service;

import jakarta.servlet.http.HttpServletResponse;

public interface ExcelExportService {

    /** 管理员：全量订单导出（.xlsx） */
    void exportAdminOrders(String status, String orderNo, HttpServletResponse response);

    /** 商家：本店订单导出（明细行） */
    void exportMerchantOrders(String status, HttpServletResponse response);

    /** 商家：本店商品导出 */
    void exportMerchantProducts(String keyword, Integer status, HttpServletResponse response);
}
