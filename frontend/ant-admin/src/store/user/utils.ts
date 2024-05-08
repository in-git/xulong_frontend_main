import useUserStore from '.';
import type { Account } from './types';

/* 记住密码 */
export const rememberAccount = (account: Account) => {
  const store = useUserStore();
  const history = store.$state.loginHistory.accountHistory;
  if (history.length === 0) {
    history.push(account);
  } else {
    const result = history.find(e => {
      if (e.username !== account.username) {
        return false;
      }
      return true;
    });
    if (!result) {
      history.push(account);
    }
  }
};
export const loginHistory = () => {
  const store = useUserStore();
  return store.$state.loginHistory;
};
export const getToken = (): string => {
  const store = useUserStore();
  return store.$state.token;
};

export const setToken = (token: string) => {
  const store = useUserStore();
  store.$state.token = token;
};
