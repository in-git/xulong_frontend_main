import { COLOR, DEVICE_COLOR } from '../types/enum';
import type { Stage } from '../types/types';

export const stageConfig = ref<Stage>({
  w: 0,
  h: 0,
  id: '',
  backgroundColor: COLOR.WHITE,
  scale: 0,
  deviceColor: DEVICE_COLOR.BW,
  name: '',
  resolutionId: '',
  templateId: '',
  templateColor: '',
  goodsId: '',
  type: 0,
  version: '',
  split: '0',
  subs: [],
  components: [],
});
