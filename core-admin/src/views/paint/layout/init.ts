import { getToken } from "@/store/modules/user/utils";

// eslint-disable-next-line import/no-cycle
import { listResolution } from "@/api/service/priceTag/priceTag";
import { IResolution } from "@/api/service/resolution/types";
import { getFonts } from "@/api/service/home";
import { Font } from "@/api/service/font/types";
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
export const loadResolution = async () => {
  const token = getToken();
  if (!token) return;
  const list = await queryModel();

  if (list.code === 200) {
    resolutionList.value = [];
    list.data.forEach((item: any) => {
      resolutionList.value.push({
        title: item.description,
        ...item,
        value: item.resolutionId
      });
    });
  }
};

export const loadFontFamily = async () => {
  console.log(fontFamilyList.value);

  const res = await getFonts();
  console.log(res);

  fontFamilyList.value = res.data.map((item: Font) => {
    loadFontFromFile(item);
    return item;
  });
};
