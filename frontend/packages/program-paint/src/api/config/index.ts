import { App } from "vue";
import http from "./http";


export const axiosPlugin = {
  install(app: App): void {
    app.config.globalProperties.$axios = http as any;
  },
};

export default axiosPlugin