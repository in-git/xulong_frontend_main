import { delDictType, getDictType, listDictType } from "@/api/service/dict/type/dict.type";
import { resp } from "@/utils/form";
import router from "@/router";
import { form, resetForm, showForm } from "./form";
import { keys, query, table } from "./table";

export const list = async () => {
  table.value.loading = true;
  const data = await listDictType(query.value);
  table.value.data = data.rows;
  query.value.total = data.total;
  table.value.loading = false;
};

export const edit = async (id?: string) => {
  const targetId = id || keys.value[0];
  const data = await getDictType(targetId);
  form.value = data.data;
  showForm.value = true;
};
export const create = async () => {
  resetForm();
  showForm.value = true;
};
export const del = async (id?: string) => {
  const targetId = [id] || keys.value;
  await resp(delDictType, targetId);
  await list();
  keys.value = [];
};

export const search = () => {
  query.value.pageNum = 1;
  list();
};
export const editDictType = (dictType: string) => {
  router.push({
    path: "/dict-data/",
    query: {
      dictType
    }
  });
};
