import { mediaGroupQueue, mediaQueue } from "@/api/service/lcd-queue/lcdQueue";
import { resetForm, showForm } from "./form";
import { keys, query, queueQuery, table } from "./table";

export const list = async () => {
  table.value.loading = true;
  const data = await mediaQueue(query.value);
  query.value.total = data.total;
  table.value.data = data.rows;
  table.value.loading = false;
};

export const edit = async (id?: string) => {
  const targetId = id || keys.value[0];
  showForm.value = true;
};
export const create = async () => {
  resetForm();
  showForm.value = true;
};
export const search = async (id?: string) => {
  query.value.pageNum = 1;
  await list();
};
export const groupQueue = () => {
  mediaGroupQueue(queueQuery.value);
};
