import type { IQuery } from '@/api/config/types';
import { listGoods } from '@/api/modules/data/product/product';
import type { Product } from '@/api/modules/data/product/types';
import { tableLoading } from '@/data/table/config';
import type { DefaultColumn } from '@/types/management';

import type { Key } from 'ant-design-vue/es/table/interface';

interface ProductQuery {
  goodsName: string;
}

export const productQuery = ref<IQuery<ProductQuery>>({
  pageNum: 1,
  total: 0,
  isAsc: 'desc',
  //   orderByColumn: 'tag_code',
  pageSize: 20,
  goodsName: '',
});

export const productData = ref<Product[]>([]);

export const productKeys = ref<Key[]>([]);

export const loadProductData = async () => {
  tableLoading.value = true;
  const { data } = await listGoods(productQuery.value);

  productData.value = data.rows;
  tableLoading.value = false;
  productQuery.value.total = data.total;
};

export const productColumns: DefaultColumn = [
  // { title: "index", dataIndex: "index", slotName: "index", width: 50 },
  { title: '商品图片', dataIndex: 'goodsPhoto', width: 180, default: true },
  { title: '店名', dataIndex: 'storeName', default: true },

  { title: '商品名称', dataIndex: 'goodsName', default: true },
  { title: '条形码', dataIndex: 'barCode', default: true },

  { title: '零售价', dataIndex: 'retailPrice', default: true },

  { title: '会员价', dataIndex: 'memberPrice', default: true },
  { title: '促销价', dataIndex: 'salePrice', default: true },
  { title: '二维码', dataIndex: 'qrcodeUrl', default: true },
  { title: '计价单位', dataIndex: 'salesUnit' },
  { title: '等级', dataIndex: 'grade' },
  { title: '产地', dataIndex: 'origin' },

  { title: '保质期', dataIndex: 'shelf_life' },
  { title: '规格', dataIndex: 'specif' },
  { title: '库存', dataIndex: 'stock' },
  { title: '货号', dataIndex: 'item_no' },
  { title: '促销开始', dataIndex: 'promotion_begin' },
  { title: '促销结束', dataIndex: 'promotion_end' },
  { title: '生产日期', dataIndex: 'production_date' },
  { title: '仓库', dataIndex: 'warehouse' },
  { title: '仓位', dataIndex: 'freight_space' },
  { title: '是否共享', dataIndex: 'share' },
  // { title: "创建时间", dataIndex: "createTime" },

  //  Add this piece of code
  // { title: "扩展字段", dataIndex: "expands" },

  // { title: "ID", dataIndex: "goodsId" },
  { title: '刷新次数', dataIndex: 'refreshTimes' },
  { title: '部门', dataIndex: 'department' },
  {
    title: '操作',
    dataIndex: 'optional',
    fixed: 'right',
    width: 150,
    default: true,
  },
];
