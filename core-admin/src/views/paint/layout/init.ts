import { getToken } from "@/store/modules/user/utils";

import { Font } from "@/api/service/font/types";
import { getFonts } from "@/api/service/home";
import { queryModel, ResolutionModal } from "@/api/service/model/model";

const loadFontFromFile = (font: Font) => {
  const head = document.querySelector("head") as HTMLHeadElement;
  const style = document.createElement("style");
  style.append(
    ` @font-face{
        font-family:'${font.label}';
        src:url('${font.url}');
      }
    `
  );
  head.append(style);
  document.head.appendChild(style);
};
export const resolutionList = ref<Array<ResolutionModal>>([]);

export const fontFamilyList = ref<Font[]>([]);
/**
 * 注释: 加载价签尺寸列表
 *
 * */
export const loadResolution = async (type: "lcd" | "esl" | "all") => {
  const token = getToken();
  if (!token) return;
  const list = await queryModel(type);

  if (list.code === 200) {
    resolutionList.value = [];
    list.data.forEach((item: any) => {
      resolutionList.value.push({
        title: item.description,
        ...item,
        value: item.resolutionId
      });
    });

    let set = new Set();
    resolutionList.value = resolutionList.value.filter((v) => {
      if (set.has(v.resolutionId)) {
        return false;
      }
      set.add(v.resolutionId);
      return v;
    });
  }
};

export const loadFontFamily = async () => {
  const res = await getFonts();
  fontFamilyList.value = res.data.map((item: Font) => {
    loadFontFromFile(item);
    return item;
  });
};
