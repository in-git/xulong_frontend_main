export interface UserLogin {
  expire: number;
  type: string;
  token: string;
}
export interface Login {
  expire: number;
  type: string;
  token: string;
}
export interface UserInfo {
  menus: Menu[];
  user: UserProfile;
  roleGroup: string;
}

export interface UserProfile {
  admin: boolean;
  avatar: string;
  deptId: string;
  email: string;
  lang: string;
  loginDate: string;
  loginIp: string;
  nickName: string;
  sex: string;
  status: string;
  telephone: string;
  timezone: string;
  userId: string;
  userName: string;
}

interface Menu {
  id: string;
  label: string;
  children?: Menu[];
}
