<template>
  <div>
    <a-popover trigger="click" position="bottom" :title="t['筛选']">
      <a-button>
        <IconFilter />
      </a-button>
      <template #content>
        <a-space style="width: 400px" fill direction="vertical" size="medium">
          <a-row :align="'center'">
            <a-col :span="8"> {{ t["每页数量"] }} </a-col>
            <a-col :span="16">
              <a-radio-group
                size="mini"
                v-model="queryConfig.pageSize"
                direction="horizontal"
              >
                <a-radio :value="10 * item" v-for="item in 3" :key="item">
                  {{ 10 * item }}
                </a-radio>
              </a-radio-group>
            </a-col>
          </a-row>
          <a-row :align="'center'">
            <a-col :span="8"> 排序 </a-col>
            <a-col :span="16">
              <a-radio-group
                size="mini"
                v-model="queryConfig.orderByColumn"
                direction="horizontal"
                @change="ok"
                :options="orderList"
              >
              </a-radio-group>
            </a-col>
          </a-row>
          <a-row :align="'center'">
            <a-col :span="8"> </a-col>
            <a-col class="flex" :span="16">
              <a-button size="small" @click="reset" status="warning">
                <IconRefresh />
              </a-button>
              <a-button long size="small" type="outline" @click="ok">
                {{ t["保存"] }}
              </a-button>
            </a-col>
          </a-row>
        </a-space>
      </template>
    </a-popover>
  </div>
</template>

<script setup lang="ts">
import translate from "@/hook/useTranslate";
import { RadioOption } from "@arco-design/web-vue/es/radio/interface";
import { onMounted } from "vue";
import { ref } from "vue";

const t = translate("价签管理");
const queryConfig = ref({
  pageSize: 10,
  orderByColumn: "",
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
/**
 * todo:
 *
 * */
const reset = () => {
  queryConfig.value = {
    pageSize: 10,
    orderByColumn: "",
  };
};
const ok = () => {
  emit("update:query", { ...queryConfig.value });
  emit("ok");
};
</script>

<style lang="scss" scoped></style>
