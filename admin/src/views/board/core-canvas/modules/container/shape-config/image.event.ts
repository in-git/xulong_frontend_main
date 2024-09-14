import type { Library } from '@/api/modules/data/library';
import { currentShape } from '../../../data/shapes';
import { LIBRARY_ENUM } from '@/enum/system';

export const fileSelectorConfig = ref({
  type: LIBRARY_ENUM.IMAGE,
  show: false,
});

export const setMediaSrc = (library: Library[]) => {
  const url = library[0].uri;
  if (currentShape.value.type.includes('image')) {
    currentShape.value.cacheSrc = url;
  }
  currentShape.value.src = url;
};

export const setImage = () => {
  fileSelectorConfig.value.type = LIBRARY_ENUM.IMAGE;
  fileSelectorConfig.value.show = true;
};

export const setVideo = () => {
  fileSelectorConfig.value.type = LIBRARY_ENUM.VIDEO;
  fileSelectorConfig.value.show = true;
};
