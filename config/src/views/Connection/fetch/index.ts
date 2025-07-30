import { apiTianDianConfig, apiYunFanConfig } from '@/api/modules/datasource.api';

export const fetchYunFan = async () => {
  const { data } = await apiYunFanConfig();
  return data.data;
};

export const fetchTianDian = async () => {
  const { data } = await apiTianDianConfig();
  return data.data;
};

export const fetchStoreDataMap: Record<string, any> = {
  /* 云帆 */
  yf: fetchYunFan,
  /* 天店 */
  td: fetchTianDian,
};
