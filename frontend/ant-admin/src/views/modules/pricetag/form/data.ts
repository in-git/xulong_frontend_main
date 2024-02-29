import type { Tag } from '@/api/modules/tag/types';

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
export const showTagForm = ref(false);
export const resetTagFrom = () => {
  tagForm.value = {
    ...tagObject,
  };
};
