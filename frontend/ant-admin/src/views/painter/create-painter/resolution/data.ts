import { listResolution } from '@/api/modules/ink/resolution/resolution';
import type { Resolution } from '@/api/modules/ink/resolution/types';
import { stageConfig } from '../../data/stage';

export const resolutionList = ref<Resolution[]>([]);

export const loading = ref(true);

export const getResolutionList = async () => {
  const { data } = await listResolution();
  resolutionList.value = data.rows;
  loading.value = false;
  stageConfig.value.resolutionId = data.rows[0].resolutionId;
};
