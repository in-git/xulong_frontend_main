<template>
  <div>
    <a-popover trigger="click" position="bottom" :title="t['筛选']">
      <a-button size="small">
        <IconFilter />
      </a-button>
      <template #content>
        <a-divider class="my-12" />
        <a-space style="width: 400px" fill direction="vertical" size="medium">
          <a-space>
            <div class="filter-title">{{ t["每页数量"] }}</div>
            <a-radio-group
              size="mini"
              v-model="queryConfig.pageSize"
              direction="horizontal"
              @change="ok"
            >
              <a-radio :value="10 * item" v-for="item in 3" :key="item">
                {{ 10 * item }}
              </a-radio>
            </a-radio-group>
          </a-space>
          <a-space v-if="!orderList">
            <div class="filter-title">{{ t["排序"] }}</div>
            <a-radio-group
              size="mini"
              v-model="queryConfig.orderByColumn"
              direction="horizontal"
              @change="ok"
              :options="orderList"
            >
            </a-radio-group>
          </a-space>
          <a-space>
            <div class="filter-title">{{ t["排序规则"] }}</div>
            <a-radio-group
              size="mini"
              v-model="queryConfig.isAsc"
              direction="horizontal"
              @change="ok"
              :options="orderRuleOptions"
            >
            </a-radio-group>
          </a-space>
        </a-space>
        <a-divider class="my-12" />
        <a-space>
          <div class="filter-title"></div>
          <a-button @click="emit('ok')" size="mini">
            {{ t["刷新"] }} <IconRefresh />
          </a-button>
        </a-space>
      </template>
    </a-popover>
  </div>
</template>

<script setup lang="ts">
import translate from "@/hook/useTranslate";
import { onMounted } from "vue";
import { ref } from "vue";

const t = translate("公共模块");
const queryConfig = ref({
  pageSize: 10,
  orderByColumn: "",
  isAsc: "asc",
});
var props = defineProps<{
  query: any;
  /*排序字段的列表 */
  orderList?: Array<any>;
  /* 根据字段排序 */
  orderByColumn?: string;
}>();
const emit = defineEmits(["update:query", "update:orderByColumn", "ok"]);
onMounted(() => {
  queryConfig.value = props.query;
});
const ok = () => {
  emit("update:query", { ...queryConfig.value });
  emit("ok");
};
const orderRuleOptions = [
  {
    label: t.value["升序"],
    value: "desc",
  },
  {
    label: t.value["降序"],
    value: "asc",
  },
];
</script>

<style lang="scss" scoped>
.filter-title {
  width: 100px;
}
</style>
