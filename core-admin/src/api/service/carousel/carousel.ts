import http from "@/api/config/http";
import { IQueryParams } from "@/interface/http/IAxios";

export interface AppCarousel {
  id: null;
  picture: null;
  link: null;
  linkTarget: null;
  beginTime: null;
  endTime: null;
  enable: null;
  sort: null;
}
export const listCarousel = (query: IQueryParams) => {
  return http.request({
    url: `/app/carousel/list`,
    method: "get",
    params: query
  });
};

export const addCarousel = (data: any) => {
  return http.request({
    url: `/app/carousel`,
    method: "post",
    data
  });
};

export const updateCarousel = (data: any) => {
  return http.request({
    url: `/app/carousel`,
    method: "put",
    data
  });
};
export const getCarousel = (id: string) => {
  return http.request({
    url: `/app/carousel/${id}`,
    method: "get"
  });
};
export const deleteCarousel = (id: string) => {
  return http.request({
    url: `/app/carousel/${id}`,
    method: "delete"
  });
};
