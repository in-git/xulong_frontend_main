import { fetchLabelOptions } from '@/api/modules/lcd/lcd-device';

export const options = [];
export const labelOptions = ref();
const getLabelOptions = async () => {
  const { data } = await fetchLabelOptions(true);
  labelOptions.value = data.data;
};
export const getOptions = () => {
  getLabelOptions();
};
