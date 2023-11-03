import { setNickname, getNickname, getToken } from '@/store/modules/user/utils';
import { ref } from 'vue';
// eslint-disable-next-line import/no-cycle
import { listResolution } from '@/api/service/device/device';
import { nanoid } from 'nanoid';
import { IResolution } from '@/api/service/resolution/resolution';

export const resolutionlist = ref([] as Array<IResolution>);
/**
 * 注释: 加载价签尺寸列表
 *
 * */
export const loadResolution = async () => {
  const token = getToken();
  if (!token) return;
  const list = await listResolution();

  if (list.code === 200) {
    resolutionlist.value = [];
    list.rows.forEach((item: any) => {
      resolutionlist.value.push({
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
