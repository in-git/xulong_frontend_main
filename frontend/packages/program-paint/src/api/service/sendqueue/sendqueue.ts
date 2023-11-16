import { IQueryParams, ITableResponse } from '@/interface/http/IAxios';
import http from '@/api/config/http';
import { QueueGroup, QueueItem } from './types';

// 查询下发队列列表
export function listSendqueue(
  query?: IQueryParams
): Promise<ITableResponse<QueueItem>> {
  return http.request({
    url: '/sendqueue/sendqueue/list',
    method: 'get',
    params: query,
  });
}

// 查询下发队列详细
// export function getSendqueue(queueId) {
//   return request({
//     url: '/sendqueue/sendqueue/' + queueId,
//     method: 'get'
//   })
// }

// 删除下发队列
export function delSendqueue(queueId: Array<string>) {
  return http.request({
    url: `/sendqueue/sendqueue/${queueId.join(',')}`,
    method: 'delete',
  });
}

// 导出下发队列
// export function exportSendqueue(query) {
//   return request({
//     url: '/sendqueue/sendqueue/export',
//     method: 'get',
//     params: query
//   })
// }

// 重新下发数据
export function reissue(queueId: string) {
  return http.request({
    url: `/sendqueue/sendqueue/reissue/${queueId}`,
    method: 'put',
  });
}
export function batchReissue(batch: string) {
  return http.request({
    url: `/sendqueue/sendqueue/reissue/batch`,
    method: 'get',
    params: {
      batch,
    },
  });
}
export function groupsList(
  query?: IQueryParams
): Promise<ITableResponse<QueueGroup>> {
  return http.request({
    url: `/sendqueue/sendqueue/groupsList`,
    method: 'get',
    params: query,
  });
}
export function reissueByTime(
  type: 'min' | 'hover' | 'day',
  value: number
): Promise<ITableResponse<QueueGroup>> {
  return http.request({
    url: `/sendqueue/sendqueue/reissue`,
    method: 'get',
    params: {
      type,
      value,
    },
  });
}
