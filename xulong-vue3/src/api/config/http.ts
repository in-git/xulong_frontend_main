import { AxiosPromise, AxiosResponse } from "axios";
import { Interceptors } from "./request";
type ResultType = {
  code: number,
  msg: string,
  data: any,
}
// 请求配置
export class HttpServer {
  axios: any;
  // 获取axios实例
  constructor() {
    this.axios = new Interceptors().getInterceptors();
  }
  request(config: any): Promise<ResultType> {
    return new Promise((resolve, reject) => {
      this.axios(config).then((res: AxiosResponse) => {
        resolve(res.data);
      }).catch((err: any) => {
        reject(err)
      });
    });
  }
}

const http = new HttpServer()

export default http