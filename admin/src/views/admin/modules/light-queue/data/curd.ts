import { allowEditMenu } from './data';
import { query, table } from '../data/data';
import { lightQueueList } from '@/api/modules/esl/light-queue';
import { resetForm } from './form';

export const create = () => {
  allowEditMenu.value = true;
  resetForm();
};
export const list = async () => {
  table.value.loading = true;
  /* fetchData */
  const { data } = await lightQueueList(query.value);
  table.value.data = data.rows;
  query.value.total = data.total;
  table.value.loading = false;
};
export const edit = (id?: string) => {
  const ids = id ? [id] : table.value.keys;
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
export const search = () => {
  query.value.pageNum = 1;
  list();
};
