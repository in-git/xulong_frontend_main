import axios from 'axios';
import type { IResponse } from './types';

export const apiYunFanConfig = () => axios.get<IResponse>('/apiYunFanConfig');
export const apiTianDianConfig = () => axios.get<IResponse>('/apiTianDianConfig');
