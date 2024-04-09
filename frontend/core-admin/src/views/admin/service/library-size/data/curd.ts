import { deleteLibrarySize, librarySizeList } from "@/api/service/library/size";
import { sizeResetForm, sizeShowForm } from "./form";
import { sizeKeys, sizeQuery, sizeTable } from "./table";

export const sizeList = async () => {
  sizeTable.value.loading = true;
  const data = await librarySizeList();
  sizeTable.value.data = data.rows;
  sizeQuery.value.total = data.total;
  sizeTable.value.loading = false;
};

export const sizeEdit = async (id?: number) => {};
export const sizeCreate = async () => {
  sizeResetForm();
  sizeShowForm.value = true;
};
export const sizeDelete = async (id?: string) => {
  const targetId = id || sizeKeys.value[0];
  deleteLibrarySize([targetId]);
  await sizeList();
  sizeKeys.value = [];
};
