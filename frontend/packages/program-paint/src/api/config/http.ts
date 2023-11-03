import { AxiosRequestConfig, AxiosResponse } from 'axios';
// eslint-disable-next-line import/no-cycle
import { Interceptors } from './request';
// 请求配置
export class HttpServer {
  axios: any;

  // 获取axios实例
  constructor() {
    this.axios = new Interceptors().getInterceptors();
  }

  request(config: AxiosRequestConfig): Promise<any> {
    return new Promise((resolve, reject) => {
      this.axios(config)
        .then((res: AxiosResponse) => {
          resolve(res);
        })
        .catch((err: any) => {
          reject(err);
        });
    });
  }
}

const http = new HttpServer();
export const host = import.meta.env.VITE_BASEURL;
export default http;
