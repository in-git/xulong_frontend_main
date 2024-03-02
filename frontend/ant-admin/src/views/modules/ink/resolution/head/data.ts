import { openWin } from '@/data/config/window';
import ResolutionFormVue from '../form/ResolutionForm.vue';

export const openResolutionForm = () => {
  openWin({
    id: 'resolution',
    component: markRaw(ResolutionFormVue),
    title: 'Edit Resolution',
  });
};
