import type { DraggableProps } from '../../types/types';

export interface DraggableGroup {
  x: number;
  y: number;
  w: number;
  h: number;
  scale: number;
  allowSelection: boolean;
  selectedComponents: DraggableProps[];
}
export const groupConfig = ref<DraggableGroup>({
  x: 0,
  y: 0,
  w: 0,
  h: 0,
  allowSelection: false,
  selectedComponents: [],
  scale: 1,
});
