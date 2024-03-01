import type { UserInfo, UserProfile } from '@/api/modules/auth/user/types';

export const userInfo = ref<UserInfo>();
export const userModel = ref<Partial<UserProfile>>({
  nickName: '',
  avatar: '',
  deptId: '',
  email: '',
  lang: '',
  loginDate: '',
  loginIp: '',
  sex: '',
  status: '',
  telephone: '',
  timezone: '',
  userId: '',
  userName: '',
});
export const security = ref({
  newPassword: '',
  oldPassword: '',
  confirm: '',
});
