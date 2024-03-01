import type { Tag } from '@/api/modules/ink-screen/tag/types';
import { openWin } from '@/data/config/window';
import TagFormVue from './TagForm.vue';

let tagObject: Tag = {
  tagId: '',
  tagCode: '',
  resolutionId: '',
  tagColor: '1',
  tagModel: '',
  bindMode: '',
  status: '',
  rssi: 0,
  soc: 0,
  fwTarget: '',
  location: '',
  deptId: '',
  upgraded: '',
  resolutionDesc: '',
  resolutionWidth: 0,
  resolutionHeight: 0,
  nlast: 0,
  goodsList: [],
};
export const tagForm = ref<Tag>(tagObject);
export const resetTagFrom = () => {
  tagForm.value = {
    ...tagObject,
  };
};
export const openTagForm = () => {
  openWin({
    component: markRaw(TagFormVue),
    title: 'Edit Tag',
  });
};
