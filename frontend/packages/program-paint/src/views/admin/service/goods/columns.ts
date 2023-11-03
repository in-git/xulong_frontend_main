import translate from '@/hook/useTranslate';
import { TableColumnData } from '@arco-design/web-vue/es/table/interface';
import { TransferItem } from '@arco-design/web-vue/es/transfer/interface';
import { ref } from 'vue';

const t = translate('商品信息');
export const fixedFields: Array<TableColumnData> = [
  // { title: "index", dataIndex: "index", slotName: "index", width: 50 },
  { title: '商品图片', dataIndex: 'goodsPhoto', width: 180 },
  { title: '店名', dataIndex: 'storeName' },

  { title: '商品名称', dataIndex: 'goodsName', slotName: 'goodsName' },
  { title: '条形码', dataIndex: 'barCode' },

  { title: '零售价', dataIndex: 'retailPrice' },

  { title: '会员价', dataIndex: 'memberPrice' },
  { title: '促销价', dataIndex: 'salePrice' },
  { title: '二维码', dataIndex: 'qrcodeUrl' },
  { title: '计价单位', dataIndex: 'salesUnit' },
  // { title: "创建时间", dataIndex: "createTime" },

  //  Add this piece of code
  // { title: "扩展字段", dataIndex: "expands" },

  // { title: "ID", dataIndex: "goodsId" },
  { title: '刷新次数', dataIndex: 'refreshTimes' },
  { title: '部门', dataIndex: 'department' },
  {
    title: '操作',
    dataIndex: 'optional',
    slotName: 'optional',
    fixed: 'right',
    width: 150,
  },
];
const columns = ref<Array<TableColumnData>>([]);

export const transferColumns = (): TransferItem[] => {
  return fixedFields.map((e: any) => {
    return {
      label: t.value[e.title] || e.title,
      value: e.dataIndex,
      disabled: false,
    };
  });
};

export default columns;
