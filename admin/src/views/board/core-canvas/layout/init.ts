import { type IResolution, listResolution } from '@/api/modules/data/resolution';
import { getToken } from '@/store/user/utils';

export const resolutionList = ref([] as Array<IResolution>);
/**
 * 注释: 加载价签尺寸列表
 *
 * */
export const loadResolution = async () => {
  const token = getToken();
  if (!token) return;
  const { data } = await listResolution({
    pageSize: 100,
    pageNum: 1,
  });

  if (data.code === 200) {
    resolutionList.value = [];
    data.rows.forEach((item: any) => {
      resolutionList.value.push({
        title: item.description,
        ...item,
        value: item.resolutionId,
      });
    });
  }
};
