import http from '@/api/config/http';

// 下发队列
// 首页信息
export function getHomePageState(type = 1) {
  return http.request({
    url: `/v2/sys/api/state/${type}`,
    method: 'get',
  });
}
export const getFonts = () => {
  return http.request({
    url: '/v2/sys/api/fonts',
    method: 'get',
  });
};
