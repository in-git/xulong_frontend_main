import { openWin } from '@/data/config/window';
import FieldFormVue from '../form/FieldForm.vue';

export const openFieldForm = () => {
  openWin({
    component: markRaw(FieldFormVue),
    title: 'Edit Field',
    id: 'fieldForm',
  });
};
