import type { UserProfile } from '@/api/modules/auth/user/types';
import type { UserRouters } from '@/api/modules/ink/menu/types';

export interface Account {
  username: string;
  password: string;
  remember: boolean;
}

export interface LoginHistory {
  /* 登陆页面历史账号列表 */
  accountHistory: Account[];
  /* 登录页面表单记住账号 */
  remember: Account;
}

export interface UserState {
  /* 首页历史登录相关 */
  loginHistory: LoginHistory;
  token: string;
  userInfo: UserProfile;
  menus: UserRouters[];
}
