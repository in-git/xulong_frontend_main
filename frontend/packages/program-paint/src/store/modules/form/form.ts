import { defineStore } from 'pinia';
import { getTableConfig } from './data';

// eslint-disable-next-line import/prefer-default-export
export const formStore = defineStore('form', {
  state: () => {
    return {
      tag: {
        defaultField: [
          'index',
          'tagCode',
          'storeName',
          'refreshTimes',
          'resolutionDesc',
          'optional',
          'templateName',
          'goodsName',
          'imgSrc',
          'stationName',
        ],
        tableConfig: getTableConfig(),
      },
      goods: {
        defaultField: [
          'optional',
          'index',
          'goodsName',
          'storeName',
          'barCode',
          'retailPrice',
        ],
        tableConfig: getTableConfig(),
      },
      queue: {
        defaultField: [
          'tagCode',
          'goodsName',
          'status',
          'err',
          'sendTime',
          'index',
          'optional',
        ],
      },
    };
  },
  persist: true,
});
