import { IUser } from "@/api/service/user/types";
import { storeToRefs } from "pinia";
import { userStore } from "./user";

/**
 * 注释: 存储用户信息
 *
 * */
export const setUserInfo = (userInfo: any) => {
  const store = storeToRefs(userStore());
  store.userInfo.value = userInfo;
};

/**
 * 注释: 获取用户信息
 *
 * */
export const getUserInfo = (): IUser => {
  const store = storeToRefs(userStore());
  return store.userInfo.value;
};
/**
 * 注释: 清空token
 *
 * */
export const clearToken = () => {
  const store = storeToRefs(userStore());
  store.token.value = "";
};
/**
 * 注释: 清空所有用户数据
 *
 * */
export const deleteUserInfo = () => {
  const store = userStore();
  store.$state.token = "";
  store.$state.userInfo = null;
  store.$state.nickname = "";
};

/**
 * 注释: 设置token
 *
 * */
export const setToken = (token: string) => {
  const store = storeToRefs(userStore());
  store.token.value = token;
};

/**
 * 注释: 导出token
 *
 * */
export const getToken = () => {
  return storeToRefs(userStore()).token.value;
};

/**
 * 注释: 获取用户昵称，用于聊天
 *
 * */
export const getNickname = () => {
  return storeToRefs(userStore()).nickname.value;
};

/**
 * 注释: 设置用户昵称
 *
 * */
export const setNickname = (name: string) => {
  storeToRefs(userStore()).nickname.value = name;
};
