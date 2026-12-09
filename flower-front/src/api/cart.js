import request from './request'

/** 购物车列表（含商品、店铺、库存、小计、可结算标记） */
export function getCartListApi() {
  return request.get('/customer/cart/list')
}

/** 购物车总件数（导航角标） */
export function getCartCountApi() {
  return request.get('/customer/cart/count')
}

/** 加入购物车 */
export function addCartApi(data) {
  return request.post('/customer/cart/add', data)
}

/** 修改购物车数量 */
export function updateCartApi(data) {
  return request.put('/customer/cart', data)
}

/** 删除一行 */
export function removeCartApi(id) {
  return request.delete(`/customer/cart/${id}`)
}

/** 清空购物车 */
export function clearCartApi() {
  return request.delete('/customer/cart/clear')
}
