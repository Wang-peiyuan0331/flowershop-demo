import request from './request'

/** 顾客退款 / 售后：申请、我的售后分页、撤销 */
export function createAfterSaleApi(data) {
  return request.post('/customer/after-sale', data)
}

export function getMyAfterSalePageApi(params) {
  return request.get('/customer/after-sale/page', { params })
}

export function cancelAfterSaleApi(id) {
  return request.post(`/customer/after-sale/${id}/cancel`)
}

/** 售后凭证图上传（复用通用上传接口，返回 { url, fileName }） */
export function uploadAfterSaleImageApi(file) {
  const formData = new FormData()
  formData.append('file', file)
  return request.post('/upload/image', formData, {
    headers: { 'Content-Type': 'multipart/form-data' }
  })
}
