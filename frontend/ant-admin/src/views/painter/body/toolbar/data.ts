import { DragOutlined } from '@ant-design/icons-vue';
import { painterConfig } from '../data';

export const functions = [
  {
    tip: 'Drag panel',
    icon: markRaw(DragOutlined),
    action() {
      painterConfig.value.allowDrag = !painterConfig.value.allowDrag;
    },
    active: () => painterConfig.value.allowDrag,
  },
];

export const viewOptions = [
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
