import request from './request'

/**
 * 我的收藏：商品与店铺共用 favorite 表，接口按类型分开
 * 商品走 /spu/**，店铺走 /shop/**
 */

/** 我收藏的商品分页 */
export function getFavoriteSpuPageApi(params) {
  return request.get('/customer/favorite/spu/page', { params })
}

/** 兼容旧调用：等同「我收藏的商品分页」 */
export function getFavoritePageApi(params) {
  return getFavoriteSpuPageApi(params)
}

/** 我收藏的店铺分页 */
export function getFavoriteShopPageApi(params) {
  return request.get('/customer/favorite/shop/page', { params })
}

/** 收藏商品 */
export function addFavoriteApi(spuId) {
  return request.post(`/customer/favorite/spu/${spuId}`)
}

/** 取消收藏商品 */
export function cancelFavoriteApi(spuId) {
  return request.delete(`/customer/favorite/spu/${spuId}`)
}

/** 商品是否已收藏 */
export function checkFavoriteApi(spuId) {
  return request.get(`/customer/favorite/spu/check/${spuId}`)
}

/** 收藏店铺 */
export function addShopFavoriteApi(merchantId) {
  return request.post(`/customer/favorite/shop/${merchantId}`)
}

/** 取消收藏店铺 */
export function cancelShopFavoriteApi(merchantId) {
  return request.delete(`/customer/favorite/shop/${merchantId}`)
}

/** 店铺是否已收藏 */
export function checkShopFavoriteApi(merchantId) {
  return request.get(`/customer/favorite/shop/check/${merchantId}`)
}
