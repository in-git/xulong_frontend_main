import request from '@/utils/request'

// 查询下发队列列表
export function listSendqueue(query) {
  return request({
    url: '/sendqueue/sendqueue/list',
    method: 'get',
    params: query
  })
}

// 查询下发队列详细
export function getSendqueue(queueId) {
  return request({
    url: '/sendqueue/sendqueue/' + queueId,
    method: 'get'
  })
}

// 新增下发队列
export function addSendqueue(data) {
  return request({
    url: '/sendqueue/sendqueue',
    method: 'post',
    data: data
  })
}

// 修改下发队列
export function updateSendqueue(data) {
  return request({
    url: '/sendqueue/sendqueue',
    method: 'put',
    data: data
  })
}

// 删除下发队列
export function delSendqueue(queueId) {
  return request({
    url: '/sendqueue/sendqueue/' + queueId,
    method: 'delete'
  })
}

// 导出下发队列
export function exportSendqueue(query) {
  return request({
    url: '/sendqueue/sendqueue/export',
    method: 'get',
    params: query
  })
}

// 重新下发数据
export function reissue(queueId) {
  return request({
    url: '/sendqueue/sendqueue/reissue/' + queueId,
    method: 'put'
  })
}