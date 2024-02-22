import request from '@/utils/request'

// 价签调频
export function getPriceTagChange() {
  return request({
    url: '/home/stat/priceTagChange',
    method: 'get'
  })
}

// 下发队列
export function getPullList() {
  return request({
    url: '/home/stat/pullList',
    method: 'get'
  })
}

// 价签状态
export function getPriceTagStatus() {
  return request({
    url: '/home/stat/priceTagStatus',
    method: 'get'
  })
}

// 首页信息
export function getHomePageState() {
  return request({
    url: '/v2/sys/api/state',
    method: 'get'
  })
}

// 充值和提现
export function getStationStatus() {
  return request({
    url: '/home/stat/stationStatus',
    method: 'get'
  })
}

export function getVersion() {
  return request({
    url: '/common/version',
    method: 'get'
  })
}
