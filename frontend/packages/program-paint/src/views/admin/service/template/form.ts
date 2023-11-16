import { ITemplate } from '@/api/service/template/types';
import { ref } from 'vue';

const formObject: ITemplate = {
  templateId: '',
  templateName: '',
  resolutionId: '',
  templateColor: '',
  templateData: null,
  imgSrc: '',
  scale: 0,
  deptId: '',
  share: '0',
  resolution: {
    resolutionId: '',
    width: 0,
    height: 0,
    description: '',
    dpi: 0,
    scale: 0,
    toRotate: 0,
  },
  resolutionDesc: '',
  resolutionWidth: 0,
  resolutionHeight: 0,
};
export const form = ref<ITemplate>({
  ...formObject,
});
export function resetForm() {
  form.value = {
    ...formObject,
  };
}
export const orderList = [];
