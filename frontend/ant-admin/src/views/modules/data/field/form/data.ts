import type { Field } from '@/api/modules/data/field/types';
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
    label: 'Allow',
  },
  {
    value: '1',
    label: 'Forbidden',
  },
];
export const resetFieldForm = () => {
  fieldForm.value = {
    ...fieldObject,
  };
};
