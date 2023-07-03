<template>
  <div>
    <a-card
      title="表配置"
      :bordered="false"
      style="width: 350px"
      :body-style="{ padding: '0' }"
    >
      <a-collapse
        :default-active-key="['1', '2', '3']"
        destroy-on-hide
        class="mt-8"
      >
        <a-collapse-item header="基本配置" key="1">
          <a-space fill direction="vertical" size="small">
            <div class="flex align-center">
              <div class="settings-title">斑马线</div>
              <a-switch
                size="small"
                v-model="tableConfig.stripe"
              ></a-switch>
            </div>

            <div class="flex align-center">
              <div class="settings-title">允许拖拽</div>
              <a-switch
                size="small"
                v-model="tableConfig.columnResizable"
              ></a-switch>
            </div>

            <div class="flex align-center">
              <div class="settings-title">鼠标滑过</div>
              <a-switch size="small" v-model="tableConfig.hoverable"></a-switch>
            </div>
            <div class="flex align-center">
              <div class="settings-title">显示表头</div>
              <a-switch
                size="small"
                v-model="tableConfig.showHeader"
              ></a-switch>
            </div>
            <div class="flex align-center">
              <div class="settings-title">尺寸</div>
              <a-radio-group
                type="button"
                size="mini"
                v-model="tableConfig.size"
              >
                <a-radio value="mini">小</a-radio>
                <a-radio value="small">中</a-radio>
                <a-radio value="medium">大</a-radio>
                <a-radio value="large">最大</a-radio>
              </a-radio-group>
            </div>
          </a-space>
        </a-collapse-item>

        <!--  边框配置 -->
        <a-collapse-item header="边框配置" key="2">
          <div class="flex align-center">
            <div class="settings-title">内边框</div>
            <a-switch
              size="small"
              v-model="tableConfig.bordered.cell"
            ></a-switch>
          </div>
          <div class="flex align-center">
            <div class="settings-title">外边框</div>
            <a-switch
              size="small"
              v-model="tableConfig.bordered.wrapper"
            ></a-switch>
          </div>
          <div class="flex align-center">
            <div class="settings-title">表头边框</div>
            <a-switch
              size="small"
              v-model="tableConfig.bordered.headerCell"
            ></a-switch>
          </div>
        </a-collapse-item>

        <!-- 分页配置 -->
        <a-collapse-item header="分页配置" key="3">
          <div class="flex align-center">
            <div class="settings-title">分页位置</div>
            <a-select
              v-model="tableConfig.pagePosition"
              :options="pagePositionList"
            ></a-select>
          </div>
        </a-collapse-item>
      </a-collapse>
    </a-card>
  </div>
</template>

<script setup lang="ts">
import { TableConfig } from "@/store/modules/form/types";
/**
 * todo:
 *
 * */
const props = defineProps<{
  tableConfig: TableConfig;
}>();
//  ["tl", "top", "tr", "bl", "bottom", "br"]
const pagePositionList = [
  {
    label: "右下",
    value: "br",
  },
  {
    label: "下方",
    value: "bottom",
  },
  {
    label: "右上",
    value: "tr",
  },
  {
    label: "上方",
    value: "top",
  },
  {
    label: "左上",
    value: "tl",
  },
  {
    label: "右上",
    value: "tr",
  },
];
</script>

<style lang="scss" scoped>
.settings-title {
  width: 120px;
}
</style>
