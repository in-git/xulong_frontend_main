import type { IQuery } from '@/api/config/types';
import { listResolution } from '@/api/modules/ink-screen/resolution/resolution';
import type { Resolution } from '@/api/modules/ink-screen/resolution/types';
import type { DefaultColumn } from '@/types/management';
import type { Key } from 'ant-design-vue/es/table/interface';

export const resolutionLoading = ref<boolean>(false);
export const resolutionColumns: DefaultColumn = [
  { title: '宽度', dataIndex: 'width', default: true },
  { title: '高度', dataIndex: 'height', default: true },
  { title: '描述', dataIndex: 'description', default: true },
  { title: 'DPI', dataIndex: 'dpi', default: true },
  { title: '缩放', dataIndex: 'scale', default: true },
  { title: '颜色', dataIndex: 'color', default: true },
  { title: '模式', dataIndex: 'mode', default: true },
  { title: 'Code', dataIndex: 'code', default: true },
  { title: '旋转', dataIndex: 'toRotate', default: true },
  { title: 'ID', dataIndex: 'resolutionId' },
  { title: '操作', dataIndex: 'optional', width: 120, fixed: 'right', default: true },
];

export const resolutionQuery = ref<IQuery>({
  pageNum: 1,
  total: 0,
  isAsc: 'desc',
  pageSize: 40,
});
export const resolutionData = ref<Resolution[]>([]);
export const resolutionKeys = ref<Key[]>([]);

export const loadResolutionData = async () => {
  resolutionLoading.value = true;
  const { data } = await listResolution();
  resolutionData.value = data.rows;
  resolutionQuery.value.total = data.total;
  resolutionLoading.value = false;
};
