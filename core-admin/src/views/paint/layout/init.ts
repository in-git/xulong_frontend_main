import { getToken } from "@/store/modules/user/utils";
import { ref } from "vue";
// eslint-disable-next-line import/no-cycle
import { listResolution } from "@/api/service/priceTag/priceTag";
import { IResolution } from "@/api/service/resolution/types";

export const resolutionList = ref([] as Array<IResolution>);
/**
 * 注释: 加载价签尺寸列表
 *
 * */
export const loadResolution = async () => {
  const token = getToken();
  if (!token) return;
  const list = await listResolution({
    pageSize: 100,
    pageNum: 1
  });

  if (list.code === 200) {
    resolutionList.value = [];
    list.rows.forEach((item: any) => {
      resolutionList.value.push({
        title: item.description,
        ...item,
        value: item.resolutionId
      });
    });
  }
};
