import { TemplateStatistics } from '@/api/service/template/types';
import { ref } from 'vue';
import { StatisticsList } from '../types';

export const templateColumns = [
  {
    title: '模板名称',
    dataIndex: 'templateName',
  },
  {
    title: '操作',
    dataIndex: 'optional',
    slotName: 'optional',
  },
];

export const templateList = ref<TemplateStatistics[]>([]);

export const statisticsList = ref<StatisticsList[]>([]);
