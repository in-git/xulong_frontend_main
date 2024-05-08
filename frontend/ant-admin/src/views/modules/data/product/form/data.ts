import type { Product } from '@/api/modules/data/product/types';
import { openWin } from '@/data/config/window';
import ProductForm from './ProductForm.vue';

const productObj = {
  goodsId: '',
  goodsName: '',
  barCode: '',
  refreshTimes: '',
  department: '',
  share: '',
  deptId: '',
  createTime: '',
  disable: false,
  lastUpdate: '',
};
export const productFrom = ref<Product>({
  ...productObj,
});
export const showProductForm = () => {
  openWin({
    title: 'Edit Product',
    component: markRaw(ProductForm),
    w: 1200,
    h: 800,
    id: 'product',
  });
};
export const resetProductForm = () => {
  productFrom.value = {
    ...productObj,
  };
};
