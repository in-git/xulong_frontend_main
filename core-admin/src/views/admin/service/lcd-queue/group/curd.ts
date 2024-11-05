import { mediaGroupQueue, mediaQueue } from "@/api/service/lcd-queue/lcdQueue";
import { resetForm, showForm } from "../data/form";
import { displayDetail, keys, query, queueQuery, table } from "./table";
import { detailQuery, listDetail } from "../table/data";

export const list = async () => {
  table.value.loading = true;
  const data = await mediaGroupQueue(queueQuery.value);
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

export const getDetail = (data: any) => {
  displayDetail.value = true;
  detailQuery.value.batchName = data.batchName;
  listDetail();
};
