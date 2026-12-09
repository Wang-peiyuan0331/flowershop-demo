package org.wpy.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import org.wpy.dto.OrderCreateDTO;
import org.wpy.entity.Order;
import org.wpy.vo.OrderVO;

import java.util.List;

public interface OrderService {

    /** 顾客下单：扣库存、按商家拆单、生成订单与明细，返回本次创建的订单 */
    List<OrderVO> create(OrderCreateDTO dto);

    /** 顾客：我的订单分页 */
    IPage<Order> pageByUser(int page, int size, String status);

    /** 顾客：订单详情 */
    OrderVO detailForUser(Long orderId);

    /** 顾客：模拟支付（PAY_WAIT -> PAID） */
    void pay(Long orderId);

    /** 顾客：取消订单（回滚库存） */
    void cancel(Long orderId);

    /** 顾客：确认收货（SHIPPED -> FINISHED） */
    void confirm(Long orderId);

    /** 商家：本店订单分页 */
    IPage<Order> pageByMerchant(int page, int size, String status);

    /** 商家：订单详情 */
    OrderVO detailForMerchant(Long orderId);

    /** 商家：发货（PAID -> SHIPPED） */
    void ship(Long orderId);

    /** 管理员：全量订单分页 */
    IPage<Order> pageAll(int page, int size, String status, String orderNo);

    /** 管理员：订单详情 */
    OrderVO detailForAdmin(Long orderId);
}
