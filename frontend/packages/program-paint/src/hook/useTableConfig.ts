import { IQueryParams } from '@/interface/http/IAxios';
import { getTableConfig } from '@/store/modules/system/system.utils';
import { TableHeader } from '@/views/paint/modules/components/table/types';
import { ref, computed } from 'vue';

export default (columns: Array<TableHeader>) => {
    const comTableConfig = computed(() => {
        return getTableConfig().value;
    });
    const initColums = () => {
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
    });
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