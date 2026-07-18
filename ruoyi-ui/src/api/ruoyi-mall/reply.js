import request from '@/utils/request'

// 查询商品评价（评论）列表
export function listReply(query) {
  return request({
    url: '/ruoyi-mall/reply/list',
    method: 'get',
    params: query
  })
}

// 查询商品评价（评论）详细
export function getReply(id) {
  return request({
    url: '/ruoyi-mall/reply/' + id,
    method: 'get'
  })
}

// 新增商品评价（评论）
export function addReply(data) {
  return request({
    url: '/ruoyi-mall/reply',
    method: 'post',
    data: data
  })
}

// 修改商品评价（评论）
export function updateReply(data) {
  return request({
    url: '/ruoyi-mall/reply',
    method: 'put',
    data: data
  })
}

// 删除商品评价（评论）
export function delReply(id) {
  return request({
    url: '/ruoyi-mall/reply/' + id,
    method: 'delete'
  })
}
