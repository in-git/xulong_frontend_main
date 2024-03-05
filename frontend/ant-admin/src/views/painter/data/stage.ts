import { COLOR, DEVICE_COLOR } from '../types/enum';
import type { Stage } from '../types/types';

export const stageConfig = ref<Stage>({
  w: 296,
  h: 128,
  id: '',
  backgroundColor: COLOR.WHITE,
  scale: 1,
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
  x: 0,
  y: 0,
});
