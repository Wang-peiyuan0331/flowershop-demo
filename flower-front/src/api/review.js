import request from './request'

/** 顾客评价：我的评价分页 / 删除 / 提交 */
export function getMyReviewsApi(params) {
  return request.get('/customer/review/my/page', { params })
}

export function deleteMyReviewApi(id) {
  return request.delete(`/customer/review/${id}`)
}

export function createReviewApi(data) {
  return request.post('/customer/review', data)
}

/** 评价晒图上传（复用通用上传接口，返回 { url, fileName }） */
export function uploadReviewImageApi(file) {
  const formData = new FormData()
  formData.append('file', file)
  return request.post('/upload/image', formData, {
    headers: { 'Content-Type': 'multipart/form-data' }
  })
}
