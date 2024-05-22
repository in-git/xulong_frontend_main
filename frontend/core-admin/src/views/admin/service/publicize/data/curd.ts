import { deletePublicize, listPublicize } from "@/api/service/publicize";
import { resp } from "@/utils/form";
import { useCloned } from "@vueuse/core";
import { form, showForm, sizeResetForm } from "./form";
import { keys, query, table } from "./table";

export const list = async () => {
  table.value.loading = true;
  const data = await listPublicize(query.value);
  table.value.data = data.rows;
  table.value.loading = false;
};

export const edit = async (record?: Publicize) => {
  if (!record) return;
  form.value = useCloned(record).cloned.value;

  showForm.value = true;
};
export const create = async () => {
  sizeResetForm();
  showForm.value = true;
};
export const del = async (id?: string) => {
  const ids: string[] = [id!] || keys.value;
  await resp(deletePublicize, ids);
  await list();
  keys.value = [];
};
