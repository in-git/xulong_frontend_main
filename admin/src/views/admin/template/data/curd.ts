import { allowEditMenu } from './data';
import { query, table } from '../data/data';
import { listMenu } from '@/api/modules/menu/menu';
import type { IMenu } from '@/api/modules/menu/types';

export const create = () => {
  allowEditMenu.value = true;
};
export const list = async () => {
  table.value.loading = true;
  const { data } = await listMenu();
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
