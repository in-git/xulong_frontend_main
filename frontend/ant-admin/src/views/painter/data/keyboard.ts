import { onKeyStroke, useMagicKeys } from '@vueuse/core';
import { allowDrag } from '../body/data';
import { deleteGroup, groupConfig } from '../body/group/data';
import { copy, paste } from '../body/toolbar/data';
import { deleteShape } from './actions';
import { currentComponent } from './components';

const { Ctrl_c, Ctrl_v } = useMagicKeys();
onKeyStroke('Delete', e => {
  if (currentComponent.value) deleteShape(currentComponent.value.id);
  deleteGroup();
});

onKeyStroke('Delete', e => {
  if (currentComponent.value) deleteShape(currentComponent.value.id);
});
watch(Ctrl_c, v => {
  if (v) {
    copy();
  }
});
watch(Ctrl_v, v => {
  if (v) {
    paste();
  }
});
onKeyStroke(
  ' ',
  e => {
    groupConfig.value.allowSelection = false;
    allowDrag.value = true;
  },
  { eventName: 'keydown' },
);
onKeyStroke(
  ' ',
  e => {
    allowDrag.value = false;
    groupConfig.value.allowSelection = true;
  },
  { eventName: 'keyup' },
);
