<template>
  <div>
    <a-popover trigger="click" position="bl" :title="t['筛选']">
      <a-button size="mini">
        <IconFilter />
      </a-button>
      <template #content>
        <a-divider class="my-12" />
        <a-space style="width: 400px" fill direction="vertical" size="medium">
          <a-space v-if="!orderList">
            <div class="filter-title">{{ t['排序'] }}</div>
            <a-radio-group
              v-model="queryConfig.orderByColumn"
              size="mini"
              direction="horizontal"
              :options="orderList"
              @change="ok"
            >
            </a-radio-group>
          </a-space>
          <a-space>
            <div class="filter-title">{{ t['排序规则'] }}</div>
            <a-radio-group
              v-model="queryConfig.isAsc"
              size="mini"
              direction="horizontal"
              :options="orderRuleOptions"
              @change="ok"
            >
            </a-radio-group>
          </a-space>
        </a-space>
        <a-divider class="my-12" />
      </template>
    </a-popover>
  </div>
</template>

<script setup lang="ts">
  import translate from '@/hook/useTranslate';
  import { onMounted, ref } from 'vue';

  const t = translate('公共模块');
  const queryConfig = ref({
    pageSize: 10,
    orderByColumn: '',
    isAsc: 'asc',
  });
  const props = defineProps<{
    query: any;
    /* 排序字段的列表 */
    orderList?: Array<any>;
    /* 根据字段排序 */
    orderByColumn?: string;
  }>();
  const emit = defineEmits(['update:query', 'update:orderByColumn', 'ok']);
  onMounted(() => {
    queryConfig.value = props.query;
  });
  const ok = () => {
    emit('update:query', { ...queryConfig.value });
    emit('ok');
  };
  const orderRuleOptions = [
    {
      label: t.value['升序'],
      value: 'desc',
    },
    {
      label: t.value['降序'],
      value: 'asc',
    },
  ];
</script>

<style lang="scss" scoped>
  .filter-title {
    width: 100px;
  }
</style>
