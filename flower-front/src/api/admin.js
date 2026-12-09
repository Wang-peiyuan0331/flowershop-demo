import request from './request'

/** 平台：分类树（含禁用分类） */
export function getAdminCategoryTreeApi() {
  return request.get('/admin/category/tree')
}

export function createAdminCategoryApi(data) {
  return request.post('/admin/category', data)
}

export function updateAdminCategoryApi(data) {
  return request.put('/admin/category', data)
}

export function deleteAdminCategoryApi(id) {
  return request.delete(`/admin/category/${id}`)
}

/** 平台：全量商品分页（merchantId / keyword / status） */
export function getAdminProductPageApi(params) {
  return request.get('/admin/product/page', { params })
}

/** 平台：全量订单分页（status / orderNo） */
export function getAdminOrderPageApi(params) {
  return request.get('/admin/order/page', { params })
}

/** 平台：订单详情（含全部商品明细） */
export function getAdminOrderDetailApi(id) {
  return request.get(`/admin/order/${id}`)
}

/** 平台：订单导出 Excel（返回文件流） */
export function exportAdminOrdersApi(params) {
  return request.get('/admin/order/export', { params, responseType: 'blob' })
}

/** 平台：用户分页（keyword / role / status） */
export function getAdminUserPageApi(params) {
  return request.get('/admin/user/page', { params })
}

/** 平台：启用/禁用账号 */
export function changeAdminUserStatusApi(id, status) {
  return request.put(`/admin/user/${id}/status`, null, { params: { status } })
}

/** 平台：商家分页（keyword / status） */
export function getAdminMerchantPageApi(params) {
  return request.get('/admin/merchant/page', { params })
}

/** 平台：启用/停用店铺 */
export function changeAdminMerchantStatusApi(id, status) {
  return request.put(`/admin/merchant/${id}/status`, null, { params: { status } })
}

/** 平台：管理员操作日志分页（keyword / module / resultStatus / startTime / endTime） */
export function getAdminOperationLogPageApi(params) {
  return request.get('/admin/operation-log/page', { params })
}

/** 平台：轮播图列表（含停用） */
export function getAdminBannerListApi() {
  return request.get('/admin/banner/list')
}

export function createAdminBannerApi(data) {
  return request.post('/admin/banner', data)
}

export function updateAdminBannerApi(data) {
  return request.put('/admin/banner', data)
}

export function deleteAdminBannerApi(id) {
  return request.delete(`/admin/banner/${id}`)
}

/** 平台：公告分页（keyword / status） */
export function getAdminNoticePageApi(params) {
  return request.get('/admin/notice/page', { params })
}

export function createAdminNoticeApi(data) {
  return request.post('/admin/notice', data)
}

export function updateAdminNoticeApi(data) {
  return request.put('/admin/notice', data)
}

export function deleteAdminNoticeApi(id) {
  return request.delete(`/admin/notice/${id}`)
}
