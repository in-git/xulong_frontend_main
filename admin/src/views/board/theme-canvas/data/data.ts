import type { LcdTheme } from '@/api/modules/lcd/theme';
import type { DragBox } from '@/types/theme';
import { ref } from 'vue';

export const componentList = ref<DragBox[]>([]);
export const currentTheme = ref<LcdTheme>({
  themeId: '',
  themeName: '',
  themeBoard: '',
  deptId: null,
  background: '',
  image: [],
  scale: 0,
  imgSrc: '',
  category: '',
  share: '0',
  major: '0',
});
export const componentObj: DragBox = {
  x: 0,
  y: 0,
  w: 0,
  h: 0,
  templateId: '',
  imageSrc: '',
  id: '',
  draggable: false,
  resizable: false,
  productIds: [],
  name: '',
  z: 0,
  version: 0,
  scale: 0,
};

export const currentComponent = ref<DragBox>({
  ...componentObj,
});
