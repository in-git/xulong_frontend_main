import { Goods } from '@/api/service/goods/types';
import translate from '@/hook/useTranslate';
import { ref } from 'vue';

const t = translate('商品信息');

export const form = ref<Goods & { modal: boolean }>({
  modal: false,
  goodsId: '',
  goodsName: '',
  barCode: null,
  salesUnit: '',
  retailPrice: 0,
  memberPrice: 0,
  salePrice: 0,
  qrcodeUrl: '',
  refreshTimes: '',
  goodsPhoto: '',
  deptId: '',
  createTime: '',
  expands: {} as any,
  department: '',
  category: '',
  tagCount: [],
  /*  */
  shelfLife: '',
  specif: '',
  sku: '',
  stock: undefined,
  itemNo: '',
  promotionBegin: '',
  promotionEnd: '',
  productionDate: '',
  warehouse: '',
  freightSpace: '',
  scope: 3,
});
export const keywordOptions = [
  {
    label: t.value['商品名称'],
    value: 'goodsName',
  },
  {
    label: t.value['条形码'],
    value: 'barCode',
  },
];
export const orderOptions = [
  {
    label: t.value['会员价'],
    value: 'member_price',
  },
  {
    label: t.value['促销价'],
    value: 'sale_price',
  },
  {
    label: t.value['创建时间'],
    value: 'goods_id',
  },
];

/* 查询范围 options 列表 */
export const scopeOptions = [
  {
    label: '全部',
    value: 1,
  },
  {
    label: '本门店',
    value: 1,
  },
];
export const extendsFields = ref<any[]>([]);
export const fileList = ref<any[]>([]);
export const categoryData = ref([]);
