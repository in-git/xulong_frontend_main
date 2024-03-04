import type { IQuery } from '@/api/config/types';
import { listRole, type Role } from '@/api/modules/auth/role/role';
import { tableLoading } from '@/data/table/config';
import type { DefaultColumn } from '@/types/management';
import type { Key } from 'ant-design-vue/es/table/interface';

export const roleQuery = ref<IQuery>({
  pageNum: 1,
  total: 0,
  isAsc: 'desc',
  //   orderByColumn: 'tag_code',
  pageSize: 20,
});

export const roleData = ref<Role[]>([]);
export const roleKeys = ref<Key[]>([]);
export const loadRoleData = async () => {
  tableLoading.value = true;
  const { data } = await listRole();
  roleData.value = data.data;
  roleQuery.value.total = data.data.length;
  tableLoading.value = false;
  console.log(data);
};
export const roleColumns: DefaultColumn = [
  {
    key: 'roleName',
    title: '角色名称',
    dataIndex: 'roleName',
    default: true,
  },
  {
    key: 'roleKey',
    title: '权限字符',
    dataIndex: 'roleKey',
    default: true,
  },
  {
    key: 'roleSort',
    title: '排序',
    dataIndex: 'roleSort',
    default: true,
  },

  {
    key: 'status',
    title: '状态',
    dataIndex: 'status',
    default: true,
  },
  {
    key: 'remark',
    title: '备注',
    dataIndex: 'remark',
    default: true,
  },
  {
    key: 'actions',
    title: '操作',
    dataIndex: 'actions',
    default: true,
  },
];
