import { delThemeCategory, themeCategory, themeCategoryDetail } from "@/api/service/theme/theme";
import { form, resetForm, showForm } from "./form";
import { keys, query, table } from "./table";

export const list = async () => {
  table.value.loading = true;
  const data = await themeCategory(query.value);
  console.log(data);
  table.value.data = data.data;
  table.value.loading = false;
};

export const edit = async (id?: string) => {
  const targetId = id || keys.value[0];
  const data = await themeCategoryDetail(targetId);
  form.value = data.data;
  showForm.value = true;
};
export const create = async () => {
  resetForm();
  showForm.value = true;
};
export const del = async (id?: string) => {
  const targetId = id || keys.value;
  const ids = typeof targetId === "string" ? targetId : targetId.join(",");
  await delThemeCategory(ids);
  await list();
  keys.value = [];
};

export const search = () => {
  query.value.pageNum = 1;
  list();
};
