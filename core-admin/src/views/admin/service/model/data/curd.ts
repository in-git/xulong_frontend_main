import { delModel, modelDetail, modelList } from "@/api/service/model/model";
import { resp } from "@/utils/form";
import { form, resetForm, showForm } from "./form";
import { keys, query, table } from "./table";

export const list = async () => {
  table.value.loading = true;
  const data = await modelList(query.value);

  table.value.data = data.rows;
  table.value.loading = false;
  query.value.total = data.total;
};

export const edit = async (id?: string) => {
  const targetId = id || keys.value[0];
  const data = await modelDetail(targetId);
  // data.data.mode = `${data.data.mode}`;
  console.log(data.data);

  form.value = data.data;
  showForm.value = true;
};
export const create = async () => {
  resetForm();
  showForm.value = true;
};
export const del = async (id?: string) => {
  const ids = [id] || keys.value;
  await resp(delModel, ids);
  await list();
  keys.value = [];
};

export const search = () => {
  query.value.pageNum = 1;
  list();
};
