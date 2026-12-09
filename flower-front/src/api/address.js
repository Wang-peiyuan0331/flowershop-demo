import request from './request'

/** 收货地址簿 */
export function getAddressListApi() {
  return request.get('/customer/address/list')
}

export function createAddressApi(data) {
  return request.post('/customer/address', data)
}

export function updateAddressApi(data) {
  return request.put('/customer/address', data)
}

export function deleteAddressApi(id) {
  return request.delete(`/customer/address/${id}`)
}

export function setDefaultAddressApi(id) {
  return request.put(`/customer/address/${id}/default`)
}
