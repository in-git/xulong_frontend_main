import { useCloned } from '@vueuse/core';
import { ref } from 'vue';
import type { DraggableHistory, DraggableProps } from '../types/types';

export const pointer = ref<number>(0);

export const logs = ref<DraggableHistory[]>([]);

export const undo = (): DraggableHistory | null => {
  if (pointer.value > 0) {
    pointer.value--;
    return logs.value[pointer.value];
  }

  return null;
};

export const addToHistory = (data: DraggableProps[], name: string) => {
  logs.value[pointer.value] = {
    time: new Date().toDateString(),
    data: useCloned(data).cloned.value,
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
