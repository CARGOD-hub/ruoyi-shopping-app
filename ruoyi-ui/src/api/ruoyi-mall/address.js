import request from '@/utils/request'

// 查询用户地址列表
export function listAddress(query) {
  return request({
    url: '/ruoyi-mall/address/list',
    method: 'get',
    params: query
  })
}

// 查询用户地址详细
export function getAddress(id) {
  return request({
    url: '/ruoyi-mall/address/' + id,
    method: 'get'
  })
}

// 新增用户地址
export function addAddress(data) {
  return request({
    url: '/ruoyi-mall/address',
    method: 'post',
    data: data
  })
}

// 修改用户地址
export function updateAddress(data) {
  return request({
    url: '/ruoyi-mall/address',
    method: 'put',
    data: data
  })
}

// 删除用户地址
export function delAddress(id) {
  return request({
    url: '/ruoyi-mall/address/' + id,
    method: 'delete'
  })
}
