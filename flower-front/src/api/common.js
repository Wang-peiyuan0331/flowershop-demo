import request from './request'

/** 管理员看板 */
export function getAdminDashboardApi() {
  return request.get('/admin/dashboard')
}

/** 商家看板 */
export function getMerchantDashboardApi() {
  return request.get('/merchant/dashboard')
}

/** 首页轮播图（公开） */
export function getBannerListApi() {
  return request.get('/common/banner/list')
}

/** 前台商品列表（公开） */
export function getProductPageApi(params) {
  return request.get('/common/product/page', { params })
}

/** 公告列表（公开） */
export function getNoticePageApi(params) {
  return request.get('/common/notice/page', { params })
}

/** 公告详情（公开） */
export function getNoticeDetailApi(id) {
  return request.get(`/common/notice/${id}`)
}

/** 店铺主页信息（公开） */
export function getShopDetailApi(merchantId) {
  return request.get(`/common/shop/${merchantId}`)
}
