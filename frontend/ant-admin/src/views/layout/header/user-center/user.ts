import type { UserInfo, UserProfile } from '@/api/modules/auth/user/types';
import { userProfile } from '@/api/modules/auth/user/user';
import useUserStore from '@/store/user';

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
/* When viewing user information */
export const getUserProfile = async () => {
  const userStore = useUserStore();
  const { data } = await userProfile();
  if (data.data) {
    userInfo.value = data.data;
    userStore.$state.userInfo = data.data?.user;
  }
};
