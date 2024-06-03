import { listTheme } from "@/api/service/theme/theme";
import { showForm, sizeResetForm } from "./form";
import { keys, query, table } from "./table";

export const list = async () => {
  table.value.loading = true;
  const data = await listTheme(query.value);
  table.value.data = data.rows;
  query.value.total = data.total;
  table.value.loading = false;
};

export const edit = async (id?: string) => {
  const targetId = id || keys.value[0];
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

export const search = () => {
  query.value.pageNum = 1;
  list();
};
