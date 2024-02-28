import type { Tag } from '@/api/modules/tag/types';

export const tagForm = ref<Tag>({
  tagId: '',
  tagCode: '',
  resolutionId: '',
  tagColor: '',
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
});
export const showTagForm = ref(false);
