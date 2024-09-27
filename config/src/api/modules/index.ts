import axios from 'axios';

export const getList = () => axios.get(`/getData`);
export const stopShop = (id: string) => axios.get(`/stop/${id}`);
