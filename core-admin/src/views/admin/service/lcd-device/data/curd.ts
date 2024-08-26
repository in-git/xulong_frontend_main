import {
  deleteMedia,
  fetchMediaList,
  getMediaById,
  fetchLabelOptions,
  unboundMedia
} from "@/api/service/lcd-device/lcd-device";
import { Media } from "@/api/service/lcd-device/types";
import { listResolution } from "@/api/service/resolution/resolution";
import { IResolution } from "@/api/service/resolution/types";
import { getTheme, previewTheme } from "@/api/service/theme/theme";
import { resp } from "@/utils/form";
import { canvasConfig, componentList, currentTemplate } from "../dispatch/data/data";
import { dispatchModal, form, resetForm, showForm } from "./form";
import { keys, labelOptions, librarySizeOptions, query, resolutionList, table } from "./table";
import { deviceMode, goodsList, selectedGoods, showDispatch } from "../../device/form";
import { form as tagFrom } from "../../priceTag/data/form";

export const list = async () => {
  table.value.loading = true;
  const data = await fetchMediaList(query.value);
  table.value.data = data.rows.map((e: Media) => {
    if (e.label) {
      e.label = e.label.split(",");
    }
    return e;
  });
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
  const setOldVersion = () => {
    showDispatch.value = true;
    deviceMode.value = "lcd";
    tagFrom.value.tagId = record.mediaId;
    tagFrom.value.resolutionId = record.resolutionId;
    tagFrom.value.goodsList = record.goodsList;
    tagFrom.value.templateId = record.templateId!;
    goodsList.value = record.goodsList;
    if (!goodsList.value) {
      selectedGoods.value = [];
      goodsList.value = [
        {
          label: "a",
          value: ""
        }
      ];
    } else {
      const productItem = goodsList.value[0];
      if (!productItem) return;
      selectedGoods.value = [productItem.value];
    }
  };

  if (!record.fwVersion) {
    setOldVersion();
    return;
  }

  const version = Number(record.fwVersion.split(".").join(""));

  if (version < 130) {
    setOldVersion();
    return;
  }

  const { templateId } = form.value;
  try {
    if (templateId) {
      const { data: mediaData } = await getMediaById(record.mediaId);
      if (templateId) {
        const { data } = await getTheme(templateId);
        if (data) {
          componentList.value = data.image;
          mediaData.ref?.forEach(async (e: any, i: number) => {
            const component = componentList.value[i];
            if (component) {
              component.productIds = [e.value];
              if (e.value && component.templateId) {
                const { data: imageData } = await previewTheme(e.value, component.templateId);
                component.imageSrc = imageData;
              }
            }
          });
          currentTemplate.value = templateId;
          canvasConfig.value = data;
        }
      }
    }
    dispatchModal.value = true;
  } catch (error) {
    // error
  }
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

export const getLabelOptions = async () => {
  const data = await fetchLabelOptions(true);
  const group: any[] = [];
  data.data.forEach((e: any) => {
    e.label.split(",").forEach((v: string) => {
      group.push({
        label: v,
        value: v
      });
    });
  });

  labelOptions.value = group;
};
