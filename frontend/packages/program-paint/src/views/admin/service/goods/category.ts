import { ref } from 'vue';
import { TableColumnData } from '@arco-design/web-vue/es/table/interface';
import { GoodsCategory } from '@/api/service/goods/types';
import translate from '@/hook/useTranslate';
export const showCategory = ref(false)
export const categoryList = ref<GoodsCategory[]>([]);
const t = translate("商品信息");
const tc = translate("公共模块");

export const columns: TableColumnData[] = [
    {
        title: t.value["分类"],
        dataIndex: "categoryName",
        align: 'center'
    },
    {
        title: tc.value["操作"] ,
        dataIndex: "actions",
        slotName: 'actions',
        align: 'center'
    },
]

export const categoryName = ref<string>('')
export const selectKeys = ref<string[]>([])

export const categoryOption = async () => {

    return categoryList.value.map(e => {
        return {
            label: e.categoryName,
            value: e.categoryName
        }
    })
}