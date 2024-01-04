import { getNickname, getToken, setNickname } from '@/store/modules/user/utils';
import { ref } from 'vue';
// eslint-disable-next-line import/no-cycle
import { listResolution } from '@/api/service/device/device';
import { IResolution } from '@/api/service/resolution/resolution';
import { nanoid } from 'nanoid';

export const resolutionList = ref([] as Array<IResolution>);
/**
 * 注释: 加载价签尺寸列表
 *
 * */
export const loadResolution = async () => {
  const token = getToken();
  if (!token) return;
  const list = await listResolution();

  if (list.code === 200) {
    resolutionList.value = [];
    list.rows.forEach((item: any) => {
      resolutionList.value.push({
        title: item.description,
        ...item,
        value: item.resolutionId,
      });
    });
  }
};

export const initNickname = () => {
  const nickname = getNickname();
  if (!nickname) {
    setNickname(nanoid().slice(0, 8));
  }
};
