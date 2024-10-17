import type { Rule } from 'ant-design-vue/es/form';

export const loginTextInformation = {
  zh: {
    title: 'ESL管理系统',
    login: '登录',
    username: '用户名',
    password: '密码',
  },
  en: {
    title: 'ESL Management System',
    login: 'Login',
    username: 'Username',
    password: 'Password',
  },
};
export const loginRules: Record<string, Rule[]> = {
  username: [{ required: true }],
  password: [{ required: true }],
};
