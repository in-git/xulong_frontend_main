export const generateColumns = (columns: Array<any>) => {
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