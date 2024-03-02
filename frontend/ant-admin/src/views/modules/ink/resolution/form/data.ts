import type { Resolution } from '@/api/modules/ink/resolution/types';

export const resolutionForm = ref<Resolution>({
  resolutionId: '',
  width: 0,
  height: 0,
  code: '',
  color: '0',
  description: '',
  dpi: 0,
  mode: '',
  scale: 0,
  toRotate: '0',
});
export const showForm = () => {};
