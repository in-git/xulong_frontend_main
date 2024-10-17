import { deleteLibrary, getLibrary, libraryList } from '@/api/modules/data/library';
import { allowEditMenu, query, table } from '../data/data';
import { form, resetForm } from './form';
import { notify } from '@/utils/common/common';
import { Modal } from 'ant-design-vue';

export const create = () => {
  allowEditMenu.value = true;
  resetForm();
};
export const list = async () => {
  table.value.loading = true;
  const { data } = await libraryList(query.value);
  table.value.data = data.rows;
  table.value.loading = false;
  query.value.total = data.total;
};

export const edit = async (id?: string) => {
  const targetId = id ? id : table.value.keys[0];
  const { data } = await getLibrary(targetId);
  form.value = data.data;
  allowEditMenu.value = true;
  table.value.loading = false;
};

export const remove = async (id?: string) => {
  Modal.confirm({
    title: '是否删除',
    centered: true,
    async onOk() {
      const ids = id ? [id] : table.value.keys;
      const { data } = await deleteLibrary(ids);
      notify(data);
      await list();
    },
  });
};

export const detail = () => {
  allowEditMenu.value = true;
  table.value.loading = false;
};
export const search = () => {
  query.value.pageNum = 1;
  list();
};
