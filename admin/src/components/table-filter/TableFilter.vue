<template>
  <div>
    <a-popover trigger="click" title="字段筛选" placement="bottomRight">
      <a-tooltip title="字段筛选">
        <a-button type="link">
          <FilterOutlined />
        </a-button>
      </a-tooltip>
      <template #content>
        <div class="pop-content">
          <ul class="w-100 grid grid-cols-2 gap-x-8">
            <li v-for="item in cols">
              <div>
                {{ item.title }}
              </div>
              <div>
                <a-checkbox v-model:checked="item.show" @change="onChange"></a-checkbox>
              </div>
            </li>
          </ul>
          <div class="divider text-right">
            <a-tooltip title="更新本地数据">
              <a-button type="link" @click="reset">
                还原
                <template #icon>
                  <ReloadOutlined />
                </template>
              </a-button>
            </a-tooltip>
          </div>
        </div>
      </template>
    </a-popover>
  </div>
</template>

<script setup lang="ts">
import useColumnsStore from '@/store/columns/index';
import { formatColumns } from '@/utils/common/common';
import { type TableColumnType } from 'ant-design-vue';

interface ColumnProps extends TableColumnType {
  show?: boolean;
}
const emit = defineEmits(['update:columns']);
const cols = ref<any[]>([]);

const store = useColumnsStore();

const props = defineProps<{
  columns: ColumnProps[];
  /* 模块名，必须，用于区分本地存储的列 */
  moduleName: string;
  raw: ColumnProps[];
}>();

const onChange = () => {
  store.$state = store.$state.map(e => {
    if (e.moduleName === props.moduleName) {
      e.columns = cols.value;
      return e;
    }
    return e;
  });
  emit('update:columns', cols.value);
};
/**
 * @description:
 * 还原所有列
 */
const reset = () => {
  store.$state = store.$state.filter(e => {
    if (e.moduleName === props.moduleName) {
      // @ts-ignore
      e.columns = formatColumns(props.raw).map(e => {
        return {
          show: true,
          title: e.title,
          dataIndex: e.dataIndex,
          ...e,
        };
      });
    }
    return e;
  });
  cols.value = formatColumns(props.raw);
  onChange();
};
/**
 * @description:
 * 初始化
 * 判断本地是否存储列
 * 没有存储则创建，有则读取
 */
const init = () => {
  const target = store.$state.find(e => {
    if (e.moduleName === props.moduleName) {
      return e;
    }
    return null;
  });
  if (!target) {
    /* 初始化 */
    let columns = props.raw.map(e => {
      if (typeof e.show === 'undefined') {
        e.show = true;
      }
      return e;
    });
    store.$state.push({
      columns: columns as any,
      moduleName: props.moduleName,
    });
    cols.value = props.raw;
  } else {
    cols.value = target.columns;
  }
};
onMounted(() => {
  init();
  emit('update:columns', cols.value);
});
</script>

<style lang="scss" scoped>
.pop-content {
  width: 240px;

  li {
    display: flex;
    align-items: center;
    justify-content: space-between;
  }
}

.divider {
  border-top: 1px solid var(--border-color);
  padding-top: 8px;
  margin-top: 8px;
}
</style>
