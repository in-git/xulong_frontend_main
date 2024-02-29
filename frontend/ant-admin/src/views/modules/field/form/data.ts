import type { Field } from '@/api/modules/field/types';
import { CheckOutlined, CloseOutlined } from '@ant-design/icons-vue';
import type { SegmentedOption } from 'ant-design-vue/es/segmented/src/segmented';

export const fieldForm = ref<Field>({
  fieldId: '',
  fieldCode: '',
  fieldName: '',
  fieldType: '',
  status: '1',
  share: '',
  isDel: '',
  disable: false,
});
export const statusOptions: SegmentedOption[] = [
  {
    value: '0',
    payload: {
      title: '启用',
      icon: markRaw(CheckOutlined),
      color: 'green',
    },
  },
  {
    value: '1',
    payload: {
      title: '禁用',
      icon: markRaw(CloseOutlined),
      color: 'red',
    },
  },
];
