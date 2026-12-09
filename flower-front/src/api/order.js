import request from './request'

/** 下单（购物车结算 cartIds / 立即购买 items，跨店自动拆单，返回多个订单） */
export function createOrderApi(data) {
  return request.post('/customer/order/create', data)
}

/** 我的订单分页：status 为空表示全部 */
export function getOrderPageApi(params) {
  return request.get('/customer/order/page', { params })
}

/** 订单详情（含商品明细与店铺） */
export function getOrderDetailApi(id) {
  return request.get(`/customer/order/${id}`)
}

/** 模拟支付 */
export function payOrderApi(id) {
  return request.put(`/customer/order/${id}/pay`)
}

/** 取消订单（库存回滚） */
export function cancelOrderApi(id) {
  return request.put(`/customer/order/${id}/cancel`)
}

/** 确认收货 */
export function confirmOrderApi(id) {
  return request.put(`/customer/order/${id}/confirm`)
}
