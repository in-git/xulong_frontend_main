import type { TableColumnType } from 'ant-design-vue';

export const columns: TableColumnType[] = [
  {
    title: 'User name',
    dataIndex: 'username',
  },
  {
    title: 'Password',
    dataIndex: 'password',
  },
  {
    title: 'Shop id',
    dataIndex: 'shopid',
  },
  {
    title: 'Sync',
    dataIndex: 'sync',
  },
  {
    title: 'Edit',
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
