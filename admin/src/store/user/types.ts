import type { UserProfile } from '@/api/modules/user/types';

export interface UserHistory {
  username: string;
  password: string;
  id: string;
}
export interface UserState {
  name?: string;
  token: string;
  userInfo?: UserProfile;
  lang: string;
}
