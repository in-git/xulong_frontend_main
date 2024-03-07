import { panel } from '../right-sidebar/data';
import { currentComponent, currentStage } from './components';
import { addToHistory } from './redo';

export const toTop = (id: string) => {
  if (!currentStage.value.components) return;
  currentStage.value.components.forEach(e => {
    if (e.id === id) {
      e.z = currentStage.value.components!.length;
      addToHistory(`${e.type} to top`);
    } else {
      e.z -= 1;
    }
  });
};
export const toBottom = (id: string) => {
  if (!currentStage.value.components) return;
  currentStage.value.components.forEach(e => {
    if (e.id === id) {
      e.z = -1;
      addToHistory(`${e.type} to bottom`);
    } else {
      e.z += 1;
    }
  });
};

export const deleteShape = (id: string) => {
  if (!currentStage.value.components) return;
  currentStage.value.components = currentStage.value.components.filter(e => {
    return e.id !== id;
  });
  currentComponent.value = undefined;
  panel.value = 'stage';
  addToHistory(`Delete a element`);
};
