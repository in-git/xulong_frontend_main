import { IQueryParams } from '@/interface/http/IAxios';
import { getTableConfig } from '@/store/modules/system/system.utils';
import { TableColumnData } from '@arco-design/web-vue';
import { ref, computed } from 'vue';

export default (columns: Array<TableColumnData>) => {
    const comTableConfig = computed(() => {
        return getTableConfig().value;
    });
    const initColums = ():any => {
        return columns.map(item => {
            return {
                fixed: true,
                ellipsis: true,
                tooltip: true,
                align: "center",
                width: 100,
                slotName: item.dataIndex,
                ...item,
            }
        })
    }
    /* 已经选择的值 */
    const selectedKeys = ref([]);

    const rowSelection = ref({
        showCheckedAll: true,
        type: "checkbox",
        onlyCurrent: false,
    } as any);
    const tableConfig = ref({
        pageSize: 10,
        total: 0,
        current: 1
    })
    return {
        comTableConfig,
        tableConfig,
        rowSelection,
        selectedKeys,
        initColums
    }
}