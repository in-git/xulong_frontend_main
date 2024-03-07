import { panel } from '../right-sidebar/data';
import { currentComponent, currentStage } from './components';
import { addToHistory } from './redo';

export const getIndex = (isMax = false): number => {
  if (!currentStage.value.components) return 1;
  let data = currentStage.value.components.reduce<number[]>((acc, e) => {
    acc.push(e.z);
    return acc;
  }, []);
  if (!isMax) {
    return Math.max(...data) + 1;
  } else {
    return Math.min(...data) - 1 > 0 ? Math.min(...data) - 1 : 0;
  }
};
export const getMinIndex = (): number => {
  if (!currentStage.value.components) return 1;

  return (
    Math.max(
      ...currentStage.value.components.reduce<number[]>((acc, e) => {
        acc.push(e.z);
        return acc;
      }, []),
    ) + 1 || 1
  );
};

export const toTop = (id: string) => {
  if (!currentStage.value.components) return;

  currentStage.value.components.forEach(e => {
    if (e.id === id) {
      e.z = getIndex();
      addToHistory(`Move ${e.type} to top`);
    }
  });
};
export const toBottom = (id: string) => {
  if (!currentStage.value.components) return;
  currentStage.value.components = currentStage.value.components.filter(e => {
    if (e.id === id) {
      e.z = getIndex(true);
      addToHistory(`Move ${e.type} to bottom`);
    }
    return e;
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
