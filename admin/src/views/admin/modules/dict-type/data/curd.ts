import { delDictData, getDictData } from '@/api/modules/auth/dict.data';
import { allowEditMenu, query, table } from '../data/data';
import { form, resetForm } from './form';
import { getDictType, listDictType } from '@/api/modules/auth/dict.type';
import { notify } from '@/utils/common/common';

export const create = () => {
  allowEditMenu.value = true;
  resetForm();
};
export const list = async () => {
  table.value.loading = true;
  const { data } = await listDictType(query.value);
  table.value.loading = false;
  table.value.data = data.rows;
  query.value.total = data.total;
};

export const edit = async (id?: string) => {
  table.value.loading = true;
  const targetId = id ? id : table.value.keys[0];
  const { data } = await getDictType(targetId);
  form.value = data.data;
  allowEditMenu.value = true;
  table.value.loading = false;
};

export const remove = async (id?: string) => {
  const targetId = id ? id : table.value.keys[0];
  const { data } = await delDictData(targetId);
  notify(data);
  await list();
};

export const detail = () => {
  allowEditMenu.value = true;
  table.value.loading = false;
};
export const search = () => {
  query.value.pageNum = 1;
  list();
};
