import type { SystemRole } from '@/api/modules/auth/roles';
import type { UserDetail, UserProfile } from '@/api/modules/user/types';
import type { Rule } from 'ant-design-vue/es/form';

const formObj: UserDetail = {
  roleIds: [],
  roles: [],
  user: {
    admin: false,
    avatar: '',
    deptId: '',
    email: '',
    lang: '',
    loginDate: '',
    loginIp: '',
    nickName: '',
    sex: '',
    status: '',
    telephone: '',
    timezone: '',
    password: '',
    userId: '',
    userName: '',
    storeNo: '',
    platform: '',
    roleIds: [],
    roles: [],
  },
};

export const userData = ref<UserDetail>({
  ...formObj,
});

export const formRef = ref();

export const resetForm = () => {
  userData.value = {
    ...formObj,
  };
};
export const formRules: Record<string, Rule[]> = {
  password: [{ required: true }],
  username: [{ required: true }],
  nickname: [{ required: true }],
  email: [{ required: true }],
  telephone: [{ len: 11 }],
  deptId: [{ required: true }],
  roleIds: [{ required: true }],
  roles: [{ required: true }],
  storeNo: [{ required: true }],
};
