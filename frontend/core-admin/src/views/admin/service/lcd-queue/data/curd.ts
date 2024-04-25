import { fetchMediaQueue } from "@/api/service/lcd-device/lcd-device";
import { showForm, sizeResetForm } from "./form";
import { keys, query, table } from "./table";

export const list = async () => {
  table.value.loading = true;
  const data = await fetchMediaQueue(query.value);
  query.value.total = data.total;
  table.value.data = data.rows;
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
