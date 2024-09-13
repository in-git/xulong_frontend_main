import type { TableColumnType } from 'ant-design-vue';

export const columns: TableColumnType[] = [
  {
    title: '用户名',
    dataIndex: 'username',
  },
  {
    title: '密码',
    dataIndex: 'password',
  },
  {
    title: '店铺ID',
    dataIndex: 'shopid',
  },
  {
    title: '同步',
    dataIndex: 'sync',
  },
  {
    title: '操作',
    dataIndex: 'edit',
  },
];
export interface UserForm {
  username: string;
  password: string;
  shopid: string;
  sync: string;
  id: string;
}
export const formRef = ref();
export const userForm = ref<UserForm>({
  username: '',
  password: '',
  shopid: '',
  sync: 'OFF',
  id: '',
});
export const resetForm = () => {
  userForm.value = {
    username: '',
    password: '',
    shopid: '',
    sync: 'OFF',
    id: '',
  };
};
export const userList = ref<UserForm[]>([]);
export const visible = ref(false);
