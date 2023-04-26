<template>
  <div>
    <a-popover trigger="click" position="bottom" title="筛选">
      <a-button>
        <IconFilter />
      </a-button>
      <template #content>
        <a-space style="width: 400px" fill direction="vertical" size="medium">
          <a-row :align="'center'">
            <a-col :span="8"> 分辨率 </a-col>
            <a-col :span="16" class="flex">
              <a-select
                v-model="queryConfig.tagResolution"
                :options="ratioList"
                size="small"
              ></a-select>
              <a-button
                size="small"
                status="warning"
                @click="queryConfig.tagResolution = ''"
                ><IconRefresh
              /></a-button>
            </a-col>
          </a-row>
          <a-row :align="'center'">
            <a-col :span="8"> 状态 </a-col>
            <a-col :span="16">
              <a-radio-group
                size="mini"
                v-model="queryConfig.status"
                direction="horizontal"
              >
                <a-radio :value="'1'">离线</a-radio>
                <a-radio :value="'0'">在线</a-radio>
                <a-radio :value="''">默认</a-radio>
              </a-radio-group>
            </a-col>
          </a-row>
          <a-row :align="'center'">
            <a-col :span="8"> 每页数量 </a-col>
            <a-col :span="16">
              <a-radio-group
                size="mini"
                v-model="queryConfig.pageSize"
                direction="horizontal"
              >
                <a-radio :value="10 * item + ''" v-for="item in 3" :key="item">
                  {{ 10 * item }}
                </a-radio>
              </a-radio-group>
            </a-col>
          </a-row>
          <a-row :align="'center'">
            <a-col :span="8"> </a-col>
            <a-col class="flex" :span="16">
              <a-button size="small" @click="reset" status="warning"
                ><IconRefresh
              /></a-button>
              <a-button long size="small" type="outline" @click="ok">
                确定
              </a-button>
            </a-col>
          </a-row>
        </a-space>
      </template>
    </a-popover>
  </div>
</template>

<script setup lang="ts">
import { SelectOption } from "@arco-design/web-vue";
import { onMounted } from "vue";
import { ref } from "vue";
const queryConfig = ref({
  tagResolution: "",
  status: "",
  pageSize: 0,
});
var props = defineProps<{
  ratioList: Array<SelectOption>;
  query: any;
}>();
const emit = defineEmits(["update:query", "ok"]);
onMounted(() => {
  queryConfig.value = props.query;
});
/**
 * todo:
 *
 * */
const reset = () => {
  queryConfig.value = {
    tagResolution: "",
    status: "",
    pageSize: 0,
  };
};
const ok = () => {
  emit("update:query", {...queryConfig.value});
  emit("ok");
};
</script>

<style lang="scss" scoped></style>
