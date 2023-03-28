import { ref } from 'vue';
export const tableConfig =ref({
    loading:true,
    stripe:true,
    bordered:true,
    hoverable:true,
    size:'mini',
    tableLayoutFixed:false,
    pagination:{
    },
    showHeader:true,
    draggable:true,
    columnResizable:true,
    stickyHeader:true
})