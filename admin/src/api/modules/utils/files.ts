import { getToken } from '@/store/user/utils';
import axios from 'axios';
const BASE_URL = import.meta.env.VITE_BASEURL;
export const fileTemplate = async (url: string, params?: any) => {
  const res: any = await axios.get(BASE_URL + url, {
    headers: {
      Authorization: `Bearer ${getToken()}`,
      ContentType: 'multipart/form-data',
    },
    params,
    responseType: 'arraybuffer',
  });
  const blob = new Blob([res.data], {
    type: 'application/vnd.ms-excel',
  }); // 2.获取请求返回的response对象中的blob 设置文件类型，这里以excel为例
  const url_3 = window.URL.createObjectURL(blob); // 3.创建一个临时的url指向blob对象

  const fileName = decodeURI(res.headers['content-disposition'].split('=')[1]) || 'file.xlsx';
  // 4.创建url之后可以模拟对此文件对象的一系列操作，例如：预览、下载
  const a = document.createElement('a');
  a.href = url_3;
  a.download = fileName;
  a.click();
  // 5.释放这个临时的对象url
  window.URL.revokeObjectURL(url_3);
};
