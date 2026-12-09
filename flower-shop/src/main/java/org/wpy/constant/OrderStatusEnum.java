package org.wpy.constant;

import lombok.Getter;

/**
 * 订单状态机（对应 order.status 字段，varchar）
 *
 * PAY_WAIT ──支付成功──> PAID ──商家发货──> SHIPPED ──顾客确认收货──> FINISHED
 *    └──── 超时未支付 / 用户主动取消 ────> CANCEL
 *
 * 状态流转只允许按 {@link #canTransferTo(OrderStatusEnum)} 定义的方向走，
 * 具体校验写在 OrderService 中，数据库只存状态值。
 */
@Getter
public enum OrderStatusEnum {

    PAY_WAIT("PAY_WAIT", "待支付"),
    PAID("PAID", "待发货"),
    SHIPPED("SHIPPED", "已发货"),
    FINISHED("FINISHED", "已完成"),
    CANCEL("CANCEL", "已取消");

    private final String code;
    private final String desc;

    OrderStatusEnum(String code, String desc) {
        this.code = code;
        this.desc = desc;
    }

    public static OrderStatusEnum of(String code) {
        for (OrderStatusEnum status : values()) {
            if (status.code.equals(code)) {
                return status;
            }
        }
        return null;
    }

    /**
     * 判断当前状态能否流转到目标状态（状态机唯一合法路径）
     */
    public boolean canTransferTo(OrderStatusEnum target) {
        if (target == null || target == this) {
            return false;
        }
        return switch (this) {
            case PAY_WAIT -> target == PAID || target == CANCEL;
            case PAID -> target == SHIPPED || target == CANCEL;
            case SHIPPED -> target == FINISHED;
            case FINISHED, CANCEL -> false;
        };
    }

    /** 是否终态 */
    public boolean isFinal() {
        return this == FINISHED || this == CANCEL;
    }
}
