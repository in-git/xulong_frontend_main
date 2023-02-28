import { showLogin } from './../../layout/bus';
// 首先引入axios和上一步封装的cookie方法
import { systemStore } from '@/store/modules/system';
import { clearToken, deleteUserInfo, getToken } from '@/store/utils/user';
import axios, { AxiosInstance } from "axios";
import { setHttpWarning } from '@/modules/components/warning';


export class Interceptors {
  instance: AxiosInstance;
  constructor() {
    this.instance = axios.create({
      baseURL: "http://47.104.145.175:9020/epts-api",
      // baseURL: "http://192.168.0.166:9020/epts-api",
      timeout: 10000,
    });
    this.init()
  }
  // 初始化拦截器
  init() {
    // 请求接口拦截器
    this.instance.interceptors.request.use(
      (config) => {
        if (getToken()) {
          config.headers.set("Authorization", 'Bearer ' + getToken())
        }
        return config;
      },
      (err) => {
        console.error(err);
      }
    );

    // 响应拦截器
    this.instance.interceptors.response.use(
      (response) => {
        const res = response.data;
        /* 没有权限 */
        if (res.code === 401) {
          showLogin.value = true
          deleteUserInfo()
        }
        /* 处理参数错误 */
        if (res.code === 500) {
          console.log("123131");

          let report = {
            "请求URL": response.config.url,
            "消息": res.msg
          }
          setHttpWarning("请求错误", report);
        }
        /* 成功返回 */
        if (res.code !== 200) {
          return res.msg
        }
        if (!response.status.toString().startsWith("2") || res.code === -1) {
          // 如果状态码不是2开头或者接口code返回-1 则是返回错误信息
          return;
        }
        else {
          // 返回成功则把token存储一下
          const headers = response.headers;
          const token = headers.token;
          const refresh_token = headers["refresh-token"];
          if (token && refresh_token) {
          }
          return res;
        }
      },
      (error) => {
        if (error.message === "Request failed with status code 500") {
          console.error("系统错误,请检查API是否正常!");
          return;
        }
        let code = -110;
        if (error && error.response && error.response.status) {
          code = error.response.status;
          // 登陆过期
          if (code === 401 || code === -3) {
          }
        } else {
          let report = {
            "消息": error.message
          }
          console.log(report);
          setHttpWarning("请求超时", report);
        }
        const err = { errCode: -110, errMsg: error.message || "Error" };
        return Promise.resolve(err);
      }
    );
  }
  // 返回一下
  getInterceptors() {
    return this.instance;
  }
}