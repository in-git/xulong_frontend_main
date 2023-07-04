<template>
  <div>
    <a-tabs default-active-key="2" style="width: 350px">
      <a-tab-pane key="1" title="基本配置">
        <a-card :bordered="false" :body-style="{ paddingTop: '0' }">
          <a-space fill direction="vertical" size="small">
            <div class="flex align-center">
              <div class="settings-title">斑马线</div>
              <a-switch size="small" v-model="tableConfig.stripe"></a-switch>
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

            <div class="flex align-center">
              <div class="settings-title">表格高度</div>
              <a-input-number
                size="mini"
                style="width: 120px;"
                v-model="tableConfig.height"
              ></a-input-number>
            </div>
          </a-space>
        </a-card>
      </a-tab-pane>
      <a-tab-pane key="2" title="边框配置">
        <a-card :bordered="false" :body-style="{ paddingTop: '0' }">
          <a-space fill direction="vertical" size="small">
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

            <a-divider margin="10px"></a-divider>

            <div class="flex align-center">
              <div class="settings-title">允许拖拽</div>
              <a-switch
                size="small"
                v-model="tableConfig.columnResizable"
              ></a-switch>
            </div>
          </a-space>
        </a-card>
      </a-tab-pane>
      <a-tab-pane key="3" title="分页配置">
        <a-card :bordered="false" :body-style="{ paddingTop: '0' }">
          <a-space direction="vertical" size="small">

            <div class="flex align-center">
              <div class="settings-title">显示跳转</div>
              <a-switch
                size="small"
                v-model="tableConfig.pagination.showJumper"
                :options="pagePositionList"
              ></a-switch>
            </div>

            <div class="flex align-center">
              <div class="settings-title">分页大小</div>
              <a-switch
                size="small"
                v-model="tableConfig.pagination.showPageSize"
                :options="pagePositionList"
              ></a-switch>
            </div>

            <div class="flex align-center">
              <div class="settings-title">显示总数</div>
              <a-switch
                size="small"
                v-model="tableConfig.pagination.showTotal"
                :options="pagePositionList"
              ></a-switch>
            </div>

            <div class="flex align-center">
              <div class="settings-title">显示更多</div>
              <a-switch
                size="small"
                v-model="tableConfig.pagination.showMore"
                :options="pagePositionList"
              ></a-switch>
            </div>
            <div class="flex align-center">
              <div class="settings-title">分页位置</div>
              <a-select
                v-model="tableConfig.pagePosition"
                :options="pagePositionList"
                style="width: 120px"
                size="mini"
              ></a-select>
            </div>
            <a-divider margin="10px" />
            <div class="flex align-center">
              <div class="settings-title">简约</div>
              <a-switch
                size="small"
                v-model="tableConfig.pagination.simple"
                :options="pagePositionList"
              ></a-switch>
            </div>
          </a-space>
        </a-card>
      </a-tab-pane>
    </a-tabs>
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
    label: "左下",
    value: "bl",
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
