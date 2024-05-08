import { useCloned, useDateFormat, useNow } from '@vueuse/core';
import { ref } from 'vue';
import type { DraggableHistory } from '../types/types';
import { screenList } from './components';

export const pointer = ref<number>(0);

export const logs = ref<DraggableHistory[]>([]);

export const undo = (): DraggableHistory | null => {
  if (pointer.value > 0) {
    pointer.value--;
    return logs.value[pointer.value];
  }

  return null;
};

export const addToHistory = (name: string) => {
  logs.value[pointer.value] = {
    time: useDateFormat(useNow(), 'YYYY-MM-DD HH:mm:ss').value,
    data: useCloned(screenList.value).cloned.value,
    name,
  };
  if (logs.value.length > 0) {
    pointer.value = logs.value.length;
  } else {
    pointer.value++;
  }
};

export const recover = (index: number): DraggableHistory | null => {
  if (index > -1 && index < logs.value.length) {
    pointer.value = index;
    return logs.value[index];
  }
  return null;
};

export const unRedo = () => {
  if (pointer.value < logs.value.length - 1) {
    pointer.value++;
    return logs.value[pointer.value];
  }
};
export const clear = () => {
  logs.value = [];
  pointer.value = 0;
};
