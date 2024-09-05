<template>
  <div>
    <a-table :columns="computedComponent" v-bind="$attrs">
      <slot v-for="item in columns" :name="item.dataIndex"></slot>
    </a-table>
  </div>
</template>

<script setup lang="ts">
import { formatColumns } from '@/utils/common/common'
import type { TableColumnType } from 'ant-design-vue'

const props = defineProps<{
  columns: TableColumnType[]
}>()
const computedComponent = computed(() => {
  return formatColumns(props.columns)

})
</script>

<style lang="scss" scoped></style>
