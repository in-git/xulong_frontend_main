import { ref } from 'vue';
import { TableColumnData } from '@arco-design/web-vue/es/table/interface';
import { GoodsCategory } from '@/api/service/goods/types';
import { ref } from 'vue';
export const showCategory = ref(false)
export const categoryList = ref<GoodsCategory[]>([]);

export const categoryOption = () => {
    return categoryList.value.map(e => {
        return {
            label: e.categoryName,
            value: e.categoryName
        }
    })
}

export const columns: TableColumnData[] = [
    {
        title:"分类名",
        dataIndex:"categoryName",
        align:'center'
    },
    {
        title:"操作",
        dataIndex:"actions",
        slotName:'actions',
        align:'center'
    },
]

export const categoryName=ref<string>('')
export const selectKeys = ref<string[]>([])