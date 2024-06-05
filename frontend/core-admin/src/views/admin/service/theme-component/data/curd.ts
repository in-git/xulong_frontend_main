import { deleteThemeComponents, listThemeComponents } from "@/api/service/theme-coms/theme.coms";
import router from "@/router";
import { sizeResetForm } from "./form";
import { keys, query, table } from "./table";

export const list = async () => {
  table.value.loading = true;
  const data = await listThemeComponents(query.value);
  table.value.data = data.rows;
  query.value.total = data.total;
  table.value.loading = false;
};

export const edit = async (id?: string) => {
  const targetId = id || keys.value[0];
  router.push({
    path: "/paint",
    query: {
      id: targetId,
      lcd: "1"
    }
  });
};
export const create = async () => {
  sizeResetForm();
  router.push({
    path: "/paint"
  });
};
export const del = async (id?: string) => {
  const ids = [`${id}`] || keys.value;
  await deleteThemeComponents(ids);
  await list();
  keys.value = [];
};

export const search = () => {
  query.value.pageNum = 1;
  list();
};
