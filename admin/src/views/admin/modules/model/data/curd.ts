import { delModel, modelDetail, modelList } from '@/api/modules/esl/model';
import { allowEditMenu, query, table } from './data';
import { form, resetForm } from './form';
import { notify } from '@/utils/common/common';

export const create = () => {
  allowEditMenu.value = true;
  resetForm();
};
export const list = async () => {
  table.value.loading = true;
  const { data } = await modelList(query.value);
  table.value.loading = false;
  table.value.data = data.rows;
  query.value.total = data.total;
};

export const edit = async (id?: string) => {
  const targetId = id ? id : table.value.keys[0];
  const { data } = await modelDetail(targetId);
  form.value = data.data;
  allowEditMenu.value = true;
  table.value.loading = false;
};

export const remove = async (id?: string) => {
  const ids = id ? [id] : table.value.keys;
  const { data } = await delModel(ids);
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
