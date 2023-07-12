import { storeToRefs } from "pinia";
import { userStore } from "./user";
import { setLanguage } from "./../system/system.utils";
import { IUser } from '@/api/service/user/types';

/**
 * todo: 存储用户信息
 *
 * */
export const setUserInfo = (userInfo: any) => {
  var store = storeToRefs(userStore());
  store.userInfo.value = userInfo;
};

/**
 * todo: 获取用户信息
 *
 * */
export const getUserInfo = ():IUser => {
  var store = storeToRefs(userStore());
  return store.userInfo.value;
};

/**
 * todo: 清空所有用户数据
 *
 * */
export const deleteUserInfo = () => {
  var store = storeToRefs(userStore());
  // setLanguage("", "");
  clearToken();
  store.userInfo.value = null;
};

/**
 * todo: 设置token
 *
 * */
export const setToken = (token: string) => {
  var store = storeToRefs(userStore());
  store.token.value = token;
};

/**
 * todo: 导出token
 *
 * */
export const getToken = () => {
  return storeToRefs(userStore()).token.value;
};

/**
 * todo: 清空token
 *
 * */
export const clearToken = () => {
  var store = storeToRefs(userStore());
  store.token.value = "";
};

/**
 * todo: 获取用户昵称，用于聊天
 *
 * */
export const getNickname = () => {
  return storeToRefs(userStore()).nickname.value;
};

/**
 * todo: 设置用户昵称
 *
 * */
export const setNickname = (name: string) => {
  storeToRefs(userStore()).nickname.value = name;
};
