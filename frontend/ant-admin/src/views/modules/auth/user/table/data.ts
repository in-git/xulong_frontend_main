import type { IQuery } from '@/api/config/types';
import type { UserProfile } from '@/api/modules/auth/user/types';
import { listUser } from '@/api/modules/auth/user/user';
import { tableLoading } from '@/data/table/config';
import type { DefaultColumn } from '@/types/management';

import type { Key } from 'ant-design-vue/es/table/interface';

export const userColumns: DefaultColumn = [
  { title: '用户名', dataIndex: 'userName', default: true },
  { title: '手机号', dataIndex: 'telephone', default: true },
  // { title: "ID", dataIndex: "userId" },
  { title: '昵称', dataIndex: 'nickName', default: true },
  { title: 'Operation', dataIndex: 'operation', default: true },
];

export const userQuery = ref<IQuery>({
  pageNum: 1,
  total: 0,
  isAsc: 'desc',
  //   orderByColumn: 'tag_code',
  pageSize: 20,
});

export const userData = ref<UserProfile[]>([]);

export const userKeys = ref<Key[]>([]);

export const loadUserData = async () => {
  tableLoading.value = true;
  const { data } = await listUser(userQuery.value);
  tableLoading.value = false;
  userData.value = data.rows;
  userQuery.value.total = data.total;
  console.log(data);
};
