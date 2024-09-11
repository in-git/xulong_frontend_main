import { listTemplate } from '@/api/modules/lcd/template';
import { allowEditMenu, query, table } from '../data/data';
import { resetForm } from './form';
import { delTemplate } from '@/api/modules/esl/template';
import { notify } from '@/utils/common/common';

export const create = () => {
  allowEditMenu.value = true;
  resetForm();
};
export const list = async () => {
  table.value.loading = true;
  const { data } = await listTemplate(query.value);
  table.value.data = data.rows;
  table.value.loading = false;
  query.value.total = data.total;
};

export const edit = async (id?: string) => {
  const targetId = id ? id : table.value.keys[0];
  allowEditMenu.value = true;
  table.value.loading = false;
};

export const remove = async (id?: string) => {
  const ids = id ? [id] : table.value.keys;
  const { data } = await delTemplate(ids);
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
