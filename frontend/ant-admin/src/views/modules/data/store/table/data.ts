import type { IQuery } from '@/api/config/types';
import { listStore, type Store } from '@/api/modules/data/store/store';
import { tableLoading } from '@/data/table/config';
import type { DefaultColumn } from '@/types/management';
import type { Key } from 'ant-design-vue/es/table/interface';

export const storeData = ref<Store[]>([]);

export const storeKeys = ref<Key[]>([]);

export const storeQuery = ref<IQuery>({
  pageNum: 1,
  total: 0,
  isAsc: 'desc',
  //   orderByColumn: 'tag_code',
  pageSize: 20,
});

export const loadStoreData = async () => {
  tableLoading.value = true;
  const { data } = await listStore();
  storeData.value = data.rows;
  tableLoading.value = false;
  storeQuery.value.total = data.total;
};

export const storeColumns: DefaultColumn = [
  { title: '门店名称', dataIndex: 'storeName', default: true },
  { title: '门店管理者', dataIndex: 'storeManager', default: true },
  { title: '联系电话', dataIndex: 'telephone', default: true },
  { title: '门店设备数', dataIndex: 'equipmentCount', default: true },
  { title: '创建时间', dataIndex: 'createTime', default: true },
  { title: '编码', dataIndex: 'storeNo', default: true },
  { title: '用户名', dataIndex: 'userName', default: true },
  // { title: "ID", dataIndex: "id" },
  { title: '操作', dataIndex: 'optional', width: 180, default: true },
  // { title: "更新时间", dataIndex: "updateTime" },
  // { title: "用户ID", dataIndex: "user.userId" },
  // { title: "父级ID", dataIndex: "parentId" },
];
