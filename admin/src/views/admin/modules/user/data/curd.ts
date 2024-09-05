import { listUser } from '@/api/modules/user/user';
import { allowEditMenu, query, table } from '../data/data';
import { form, resetForm } from './form';

export const create = () => {
  allowEditMenu.value = true;
  resetForm();
};
export const list = async () => {
  table.value.loading = true;
  const { data } = await listUser(query.value);
  table.value.loading = false;
  table.value.data = data.rows;
  query.value.total = data.total;
};

export const edit = async (id?: string) => {
  const targetId = id ? id : table.value.keys[0];
  allowEditMenu.value = true;
  table.value.loading = false;
};

export const remove = async (id?: string) => {
  const ids = id ? [id] : table.value.keys;
  allowEditMenu.value = true;
  await list();
  table.value.loading = false;
};

export const detail = () => {
  allowEditMenu.value = true;
  table.value.loading = false;
};
