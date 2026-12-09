import request from './request'

/** 通用登录（三种角色共用） */
export function loginApi(data) {
  return request.post('/auth/login', data)
}

/** 顾客注册 */
export function registerCustomerApi(data) {
  return request.post('/auth/register', data)
}

/** 商家入驻 */
export function registerMerchantApi(data) {
  return request.post('/auth/merchant/register', data)
}

/** 当前登录用户信息 */
export function getInfoApi() {
  return request.get('/auth/info')
}

/** 退出登录（JWT 无状态，后端只做语义返回） */
export function logoutApi() {
  return request.post('/auth/logout')
}

/** 修改个人资料（昵称 / 手机号 / 头像） */
export function updateProfileApi(data) {
  return request.put('/auth/profile', data)
}

/** 修改登录密码（需原密码，成功后需重新登录） */
export function changePasswordApi(data) {
  return request.put('/auth/password', data)
}
