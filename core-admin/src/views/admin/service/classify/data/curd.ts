import { deleteCategory, getCateGoryDetail, listCategory } from "@/api/service/classify/classify";
import { resp } from "@/utils/form";
import { form, resetForm, showForm } from "./form";
import { keys, query, table } from "./table";

export const list = async () => {
  table.value.loading = true;
  const data = await listCategory(query.value);
  table.value.data = data.rows;
  query.value.total = data.total;
  table.value.loading = false;
  console.log(data);
};

export const edit = async (id?: string) => {
  const targetId = id || keys.value[0];
  const data = await getCateGoryDetail(targetId);
  form.value = data.data;
  showForm.value = true;
};
export const create = async () => {
  resetForm();
  showForm.value = true;
};
export const del = async (id?: string) => {
  const targetId = [id!] || keys.value;
  await resp(deleteCategory, targetId);
  await list();
  keys.value = [];
};

export const search = () => {
  query.value.pageNum = 1;
  list();
};
