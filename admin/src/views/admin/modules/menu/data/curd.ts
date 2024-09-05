import { allowEditMenu } from './data';
import { query, table } from '../data/data';

export const create = () => {
  allowEditMenu.value = true;
};
export const list = async () => {
  table.value.loading = true;
  /* fetchData */
  table.value.loading = false;
};
export const update = () => {
  allowEditMenu.value = true;
  table.value.loading = false;
};
export const remove = async () => {
  allowEditMenu.value = true;
  await list();
  table.value.loading = false;
};
export const detail = () => {
  allowEditMenu.value = true;
  table.value.loading = false;
};
