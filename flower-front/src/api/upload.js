import request from './request'

/**
 * 通用图片上传（登录即可），三种角色共用
 * 返回 { url, fileName }，url 形如 /api/upload/xxx.png
 */
export function uploadImageApi(file) {
  const formData = new FormData()
  formData.append('file', file)
  return request.post('/upload/image', formData, {
    headers: { 'Content-Type': 'multipart/form-data' }
  })
}
