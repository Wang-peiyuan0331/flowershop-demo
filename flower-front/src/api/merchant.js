import request from './request'

/** 商家：本店订单分页（含状态筛选） */
export function getMerchantOrderPageApi(params) {
  return request.get('/merchant/order/page', { params })
}

/** 商家：订单详情（含本店商品明细） */
export function getMerchantOrderDetailApi(id) {
  return request.get(`/merchant/order/${id}`)
}

/** 商家：发货（仅「待发货」状态可调用） */
export function shipMerchantOrderApi(id) {
  return request.put(`/merchant/order/${id}/ship`)
}

/** 商家：本店订单导出 Excel（返回文件流） */
export function exportMerchantOrdersApi(status) {
  return request.get('/merchant/order/export', {
    params: status ? { status } : {},
    responseType: 'blob'
  })
}

/** 商家：本店商品分页（keyword / status） */
export function getMerchantProductPageApi(params) {
  return request.get('/merchant/product/page', { params })
}

/** 商家：商品详情（SPU + SKU） */
export function getMerchantProductDetailApi(id) {
  return request.get(`/merchant/product/${id}`)
}

/** 商家：新增商品（SPU + SKU 一起提交） */
export function createMerchantProductApi(data) {
  return request.post('/merchant/product', data)
}

/** 商家：修改商品 */
export function updateMerchantProductApi(data) {
  return request.put('/merchant/product', data)
}

/** 商家：上下架 */
export function changeMerchantProductStatusApi(id, status) {
  return request.put(`/merchant/product/${id}/status`, null, { params: { status } })
}

/** 商家：删除商品（连同规格） */
export function deleteMerchantProductApi(id) {
  return request.delete(`/merchant/product/${id}`)
}

/** 商家：商品清单导出 Excel（返回文件流） */
export function exportMerchantProductsApi(params) {
  return request.get('/merchant/product/export', { params, responseType: 'blob' })
}

/** 图片上传（登录即可），返回 { url, fileName } */
export { uploadImageApi } from './upload'

/** 商家：本店评价分页（replyStatus：0 未回复 / 1 已回复 / 不传全部） */
export function getMerchantReviewPageApi(params) {
  return request.get('/merchant/review/page', { params })
}

/** 商家：回复评价 */
export function replyMerchantReviewApi(id, reply) {
  return request.put(`/merchant/review/${id}/reply`, { reply })
}

/** 商家：本店售后分页（status：PENDING/APPROVED/REJECTED/CANCELLED/COMPLETED） */
export function getMerchantAfterSalePageApi(params) {
  return request.get('/merchant/after-sale/page', { params })
}

/** 商家：同意售后申请（备注可选） */
export function approveMerchantAfterSaleApi(id, remark) {
  return request.put(`/merchant/after-sale/${id}/approve`, { remark })
}

/** 商家：驳回售后申请（备注必填） */
export function rejectMerchantAfterSaleApi(id, remark) {
  return request.put(`/merchant/after-sale/${id}/reject`, { remark })
}

/** 商家：完成退款（仅已同意的申请） */
export function completeMerchantAfterSaleApi(id, remark) {
  return request.put(`/merchant/after-sale/${id}/complete`, { remark })
}

/** 商家：店铺资料 */
export function getMerchantShopApi() {
  return request.get('/merchant/shop')
}

/** 商家：保存店铺名称 / Logo / 简介 */
export function updateMerchantShopApi(data) {
  return request.put('/merchant/shop', data)
}
