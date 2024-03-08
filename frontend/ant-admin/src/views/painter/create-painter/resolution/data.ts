import { listResolution } from '@/api/modules/ink/resolution/resolution';
import type { Resolution } from '@/api/modules/ink/resolution/types';
import { stageConfig } from '../../data/stage';

export const resolutionList = ref<Resolution[]>([]);

export const loading = ref(true);

export const getResolutionList = async () => {
  const { data } = await listResolution();
  resolutionList.value = data.rows;
  loading.value = false;
  selectResolution(data.rows[0]);
};

export const selectResolution = (item: Resolution) => {
  stageConfig.value.resolutionId = item.resolutionId;
  stageConfig.value.w = item.width;
  stageConfig.value.h = item.height;
  stageConfig.value.scale = item.scale;
  stageConfig.value.resolutionId = item.resolutionId;
};
