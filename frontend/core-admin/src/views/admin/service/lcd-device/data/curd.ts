import {
  deleteMedia,
  fetchMediaList,
  getMediaById,
  unboundMedia
} from "@/api/service/lcd-device/lcd-device";
import { Media } from "@/api/service/lcd-device/types";
import { listResolution } from "@/api/service/resolution/resolution";
import { IResolution } from "@/api/service/resolution/types";
import { getTheme } from "@/api/service/theme/theme";
import { resp } from "@/utils/form";
import { currentTemplate } from "../dispatch/data/data";
import { dispatchModal, form, resetForm, showForm } from "./form";
import { keys, librarySizeOptions, query, resolutionList, table } from "./table";

export const list = async () => {
  table.value.loading = true;
  const data = await fetchMediaList(query.value);
  table.value.data = data.rows;
  query.value.total = data.total;
  table.value.loading = false;
};

export const edit = async (id?: string) => {
  const targetId = id || keys.value[0];
  const data = await getMediaById(targetId);
  form.value = data.data;
  showForm.value = true;
};
export const create = async () => {
  resetForm();
  showForm.value = true;
};
export const del = async (id?: string) => {
  const ids = [id!] || keys.value;
  await resp(deleteMedia, ids);
  await list();
  keys.value = [];
};

export const getTagSize = async () => {
  if (!librarySizeOptions.value) {
    const data = await listResolution({
      pageSize: 20,
      pageNum: 1
    });
    librarySizeOptions.value = data.rows.map((e) => {
      return {
        label: e.description,
        value: e.resolutionId
      };
    });
  }
};
export const dispatch = async (record: Media) => {
  form.value = record;
  showForm.value = false;
  const templateId = `${form.value.templateId}`;
  if (templateId) {
    const themeData = await getTheme(templateId);
    currentTemplate.value = templateId;
    console.log(themeData);
  }

  dispatchModal.value = true;
};

export const unbound = async (id: string) => {
  await resp(unboundMedia, id);
  list();
};

export const getResolution = async () => {
  const res = await listResolution();
  resolutionList.value = res.rows.map((item: IResolution) => {
    return {
      value: item.resolutionId,
      label: item.description
    };
  });
};
