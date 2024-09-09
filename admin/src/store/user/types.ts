import type { UserProfile } from '@/api/modules/user/types';

export interface UserState {
  name?: string;
  token: string;
  userInfo?: UserProfile;
  lang: string;
  paths: Record<string, string>;
  oss: boolean;
}
