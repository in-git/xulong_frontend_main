import { listResolution } from '@/api/modules/ink/resolution/resolution';
import type { Resolution } from '@/api/modules/ink/resolution/types';

export const resolutionList = ref<Resolution[]>([]);

export const loading = ref(true);

export const currentResolution = ref<string>('');

export const getResolutionList = async () => {
  const { data } = await listResolution();
  resolutionList.value = data.rows;
  loading.value = false;
};
