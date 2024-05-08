import type { IQuery } from '@/api/config/types';
import { listGoods } from '@/api/modules/data/product/product';
import type { Product } from '@/api/modules/data/product/types';
import { tableLoading } from '@/data/table/config';
import { DeleteOutlined } from '@ant-design/icons-vue';

import type { Scope } from '@/types/management';
import { useCloned } from '@vueuse/core';
import type { Key } from 'ant-design-vue/es/table/interface';
import { productFrom, showProductForm } from '../form/data';

interface ProductQuery {
  keyword: string;
  scoped: Scope;
}

export const productQuery = ref<IQuery<ProductQuery>>({
  pageNum: 1,
  total: 0,
  isAsc: 'desc',
  orderByColumn: 'goods_id',
  pageSize: 20,
  keyword: '',
  scoped: '3',
});

export const productData = ref<Product[]>([]);
export const editProductForm = (record: Product) => {
  productFrom.value = useCloned(record).cloned.value;
  showProductForm();
};
export const productKeys = ref<Key[]>([]);

export const loadProductData = async () => {
  tableLoading.value = true;
  const { data } = await listGoods(productQuery.value);

  productData.value = data.rows;
  tableLoading.value = false;
  productQuery.value.total = data.total;
};
export const dropdownList = [
  {
    title: 'Delete',
    icon: markRaw(DeleteOutlined),
    action(record: Product) {
      console.log('delete', record);
    },
  },
];
