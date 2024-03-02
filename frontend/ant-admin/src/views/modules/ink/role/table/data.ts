import type { IQuery } from '@/api/config/types';
import { listRole } from '@/api/modules/ink/role/role';
import { tableLoading } from '@/data/table/config';
import type { DefaultColumn } from '@/types/management';
import type { Key } from 'ant-design-vue/es/table/interface';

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
  // {
  //   key: "roleId",
  //   title: "ID",
  //   dataIndex: "roleId",
  // },
  {
    key: 'actions',
    title: '操作',
    dataIndex: 'actions',
    default: true,
  },
  //   {
  //     key: "dataScope",
  //     title: "数据范围",
  //     dataIndex: "dataScope",
  //   },
  // {
  //   key: "menuCheckStrictly",
  //   title: "菜单选择权限",
  //   dataIndex: "menuCheckStrictly",
  // },
];
export const roleQuery = ref<IQuery>({
  pageNum: 1,
  total: 0,
  isAsc: 'desc',
  //   orderByColumn: 'tag_code',
  pageSize: 20,
});

export const roleData = ref<any>();
export const roleKeys = ref<Key[]>([]);
export const loadRoleData = async () => {
  tableLoading.value = true;
  const { data } = await listRole();
  roleData.value = data.rows;
  roleQuery.value.total = data.total;
  tableLoading.value = false;
};
