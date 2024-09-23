import { deleteTheme, getTheme, listTheme } from "@/api/service/theme/theme";
import { getDictList } from "@/api/service/dict/utils";
import { DICT_ENUM } from "@/enum/dict.enum";
import { componentList, componentObj, currentComponent } from "../board/data/data";
import { resetForm, showForm, themForm } from "./form";
import { keys, query, table } from "./table";

export const list = async () => {
  table.value.loading = true;
  const data = await listTheme(query.value);
  table.value.data = data.rows;
  console.log(table.value.data);

  query.value.total = data.total;
  table.value.loading = false;
};

export const edit = async (id?: string) => {
  const targetId = id || keys.value[0];
  const data = await getTheme(`${targetId}`);
  themForm.value = data.data;
  componentList.value = data.data.image;
  showForm.value = true;
};
export const create = async () => {
  componentList.value = [];
  currentComponent.value = {
    ...componentObj
  };
  resetForm();
  showForm.value = true;
};
export const del = async (id?: string) => {
  const ids: string[] = [`${id}`] || keys.value;
  await deleteTheme(ids);
  await list();
  keys.value = [];
};

export const search = () => {
  query.value.pageNum = 1;
  list();
};
export const getCategoryList = async () => {
  const data = await getDictList(DICT_ENUM.THEME_CATEGORY);
  return data;
};
