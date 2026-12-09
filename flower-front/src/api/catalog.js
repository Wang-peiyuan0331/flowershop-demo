import request from './request'

/** 前台分类树（只含启用分类） */
export function getCategoryTreeApi() {
  return request.get('/common/category/tree')
}

/** 前台商品分页：categoryId / keyword / minPrice / maxPrice / sort(price_asc|price_desc) */
export function getProductListApi(params) {
  return request.get('/common/product/page', { params })
}

/** 商品详情（SPU + SKU + 评价数/平均分） */
export function getProductDetailApi(id) {
  return request.get(`/common/product/${id}`)
}

/** 某商品的评价分页 */
export function getProductReviewApi(spuId, params) {
  return request.get(`/common/review/product/${spuId}/page`, { params })
}

/** 某商品的评价汇总：数量、平均分、好评率、星级分布 */
export function getProductReviewSummaryApi(spuId) {
  return request.get(`/common/review/product/${spuId}/summary`)
}
