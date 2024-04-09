import { showForm, sizeResetForm } from "./form";
import { sizeKeys, table } from "./table";

export const list = async () => {
  table.value.loading = true;
  table.value.loading = false;
};

export const edit = async (id?: string) => {
  const targetId = id || sizeKeys.value[0];
  showForm.value = true;
};
export const sizeCreate = async () => {
  sizeResetForm();
  showForm.value = true;
};
export const del = async (id?: string) => {
  const targetId = [id] || sizeKeys.value;
  await list();
  sizeKeys.value = [];
};
