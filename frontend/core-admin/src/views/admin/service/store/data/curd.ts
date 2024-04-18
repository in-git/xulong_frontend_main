import { editStore, listStore } from "@/api/service/store/store";
import { form, showForm, sizeResetForm } from "./form";
import { keys, query, table } from "./table";

export const list = async () => {
  table.value.loading = true;
  const data = await listStore(query.value);
  table.value.data = data.rows;
  query.value.total = data.total;
  table.value.loading = false;
};

export const edit = async (id?: string) => {
  const targetId = id || keys.value[0];
  const data = await editStore(targetId);
  console.log(data.data);

  form.value = data.data;
  showForm.value = true;
};
export const create = async () => {
  sizeResetForm();
  showForm.value = true;
};
export const del = async (id?: string) => {
  const targetId = [id] || keys.value;
  await list();
  keys.value = [];
};
