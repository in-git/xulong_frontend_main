import { currentStage } from '../../data/components';
import { panel } from '../../right-sidebar/data';
import type { DraggableProps } from '../../types/types';

export interface DraggableGroup {
  x: number;
  y: number;
  w: number;
  h: number;
  scale: number;
  id: string;
  allowSelection: boolean;
  selectedComponents: DraggableProps[];
}
const groupObject = {
  x: 0,
  y: 0,
  w: 0,
  h: 0,
  allowSelection: false,
  selectedComponents: [],
  scale: 1,
  id: '',
};

export const groupConfig = ref<DraggableGroup>({
  ...groupObject,
});
export const deleteGroup = () => {
  groupConfig.value = {
    x: 0,
    y: 0,
    w: 0,
    h: 0,
    allowSelection: false,
    selectedComponents: [],
    scale: 1,
    id: '',
  };
  panel.value = 'group';
};
export const removeChildrenFromGroup = () => {
  if (groupConfig.value.selectedComponents.length === 0) {
    return;
  }

  groupConfig.value.selectedComponents.forEach(component => {
    component.draggable = true;
    component.resizable = true;
    component.x += groupConfig.value.x;
    component.y += groupConfig.value.y;
    currentStage.value.components?.push({
      ...component,
    });
  });

  deleteGroup();
};
