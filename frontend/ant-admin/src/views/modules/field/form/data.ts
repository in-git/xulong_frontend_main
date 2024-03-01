import type { Field } from '@/api/modules/ink-screen/field/types';
import { CheckOutlined, CloseOutlined } from '@ant-design/icons-vue';
import type { SegmentedOption } from 'ant-design-vue/es/segmented/src/segmented';
const fieldObject: Field = {
  fieldId: '',
  fieldName: '',
  fieldType: '0',
  status: '0',
  share: '',
  isDel: '',
  disable: false,
};
export const fieldForm = ref<Field>(fieldObject);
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
export const resetFieldForm = () => {
  fieldForm.value = {
    ...fieldObject,
  };
};
