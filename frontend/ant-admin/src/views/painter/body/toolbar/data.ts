import { DragOutlined } from '@ant-design/icons-vue';
import { useCloned } from '@vueuse/core';
import { message } from 'ant-design-vue';
import { nanoid } from 'nanoid';
import { copied, currentComponent, currentStage, getZIndex } from '../../data/components';
import { allowDrag } from '../data';
import { groupConfig } from '../group/data';

export const functions = [
  {
    tip: 'Drag panel',
    icon: markRaw(DragOutlined),
    action() {
      allowDrag.value = !allowDrag.value;
      groupConfig.value.allowSelection = !groupConfig.value.allowSelection;
    },
    active: () => allowDrag.value,
  },
];

export const viewOptions = [
  {
    value: 0.6,
    label: '60%',
  },
  {
    value: 1,
    label: '100%',
  },
  {
    value: 1.5,
    label: '150%',
  },
  {
    value: 2,
    label: '200%',
  },
];
export const copy = () => {
  copied.value = [];
  if (groupConfig.value.selectedComponents.length > 0) {
    copied.value = useCloned(
      groupConfig.value.selectedComponents.map(e => {
        e.draggable = true;
        e.resizable = true;
        return e;
      }),
    ).cloned.value;
  } else if (currentComponent.value)
    copied.value = [useCloned(currentComponent.value).cloned.value];
  message.success('Copied');
};
export const paste = () => {
  copied.value.forEach(e => {
    if (!currentStage.value || !currentStage.value.components) return;
    else {
      e.x += 2;
      e.y += 2;
      e.id = nanoid(8);
      e.z = getZIndex();
      currentStage.value.components.push({
        ...e,
      });
    }
  });
};
