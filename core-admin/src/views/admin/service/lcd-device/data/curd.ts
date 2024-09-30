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
import { getTheme, listTheme } from "@/api/service/theme/theme";
import { resp } from "@/utils/form";
import { LcdGroup } from "@/api/service/theme/types";
import { getUserProfile } from "@/api/service/user";
import { queryModel } from "@/api/service/model/model";
import {
  canvasConfig,
  currentGroup,
  groupIndex,
  previewToggle,
  selectedProductIds
} from "../dispatch/data/data";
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
  if (librarySizeOptions.value.length === 0) {
    const data = await queryModel();
    librarySizeOptions.value = data.data.map((e) => {
      return {
        label: e.description,
        value: e.id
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
    const { data: mediaData } = await getMediaById(record.mediaId);

    let targetGroupId = "";
    if (templateId) {
      targetGroupId = templateId;
    } else {
      /* 处理未绑定模版的逻辑 */
      const { data } = await getUserProfile();
      const { groupId } = data;
      targetGroupId = groupId;
    }
    /* 处理已绑定模版的逻辑 */
    const data = await listTheme({
      groupsId: targetGroupId,
      queryType: "0"
    });
    // eslint-disable-next-line prefer-destructuring
    const targetGroup = data.rows[0];

    if (targetGroup) {
      // eslint-disable-next-line no-unsafe-optional-chaining
      const index = mediaData.ref?.length || 0;
      currentGroup.value = targetGroup;
      canvasConfig.value = targetGroup.items[index];
      groupIndex.value = index;
      mediaData.ref?.forEach(async (e: any) => {
        const goodsId = e.value;
        selectedProductIds.value.push(goodsId);
      });
      previewToggle.value += 1;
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

// export const getResolution = async () => {
//   const res = await listResolution();
//   resolutionList.value = res.rows.map((item: IResolution) => {
//     return {
//       value: item.resolutionId,
//       label: item.description
//     };
//   });
// };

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
