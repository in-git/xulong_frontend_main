import { allowEditMenu, query, roleSelectedKeys, table } from '../data/data';
import { delRole, getRole, listRole, roleMenuTreeselect } from '@/api/modules/auth/roles';
import { form, resetForm } from './form';

export const create = () => {
  allowEditMenu.value = true;
  resetForm();
};
export const list = async () => {
  table.value.loading = true;
  const { data } = await listRole(query.value);
  table.value.data = data.data;
  table.value.loading = false;
  query.value.total;
};

export const edit = async (id?: string) => {
  const targetId = id ? id : table.value.keys[0];
  const { data: formResult } = await getRole(`${targetId}`);
  const { data } = await roleMenuTreeselect(`${targetId}`);
  form.value = formResult.data;
  console.log(data);
  roleSelectedKeys.value = data.data.checkedKeys;
  allowEditMenu.value = true;
  table.value.loading = false;
};

export const remove = async (id?: string) => {
  const ids = id ? [id] : table.value.keys;
  delRole(ids);
  allowEditMenu.value = true;
  await list();
  table.value.loading = false;
};

export const detail = () => {
  allowEditMenu.value = true;
  table.value.loading = false;
};
export const search = () => {
  query.value.pageNum = 1;
  list();
};
