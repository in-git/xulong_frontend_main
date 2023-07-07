<template>
  <div>
    <a-tabs default-active-key="1" style="width: 350px">
      <a-tab-pane key="1" :title="t['基本配置']">
        <a-card :bordered="false" :body-style="{ paddingTop: '0' }">
          <a-space fill direction="vertical" size="small">
            <div class="flex align-center">
              <div class="settings-title">{{ t["斑马线"] }}</div>
              <a-switch size="small" v-model="tableConfig.stripe"></a-switch>
            </div>

            <div class="flex align-center">
              <div class="settings-title">{{ t["鼠标滑过"] }}</div>
              <a-switch size="small" v-model="tableConfig.hoverable"></a-switch>
            </div>

            <div class="flex align-center">
              <div class="settings-title">{{ t["显示表头"] }}</div>
              <a-switch
                size="small"
                v-model="tableConfig.showHeader"
              ></a-switch>
            </div>

            <div class="flex align-center">
              <div class="settings-title">{{ t["尺寸"] }}</div>
              <a-select
                type="button"
                size="mini"
                style="width: 120px"
                v-model="tableConfig.size"
                :options="sizeOption"
              >
              </a-select>
            </div>

            <div class="flex align-center">
              <div class="settings-title">{{ t["表格高度"] }}</div>
              <a-input-number
                size="mini"
                style="width: 120px"
                v-model="tableConfig.height"
              ></a-input-number>
            </div>
          </a-space>
        </a-card>
      </a-tab-pane>
      <a-tab-pane key="2" :title="t['边框配置']">
        <a-card :bordered="false" :body-style="{ paddingTop: '0' }">
          <a-space fill direction="vertical" size="small">
            <div class="flex align-center">
              <div class="settings-title">{{ t["内边框"] }}</div>
              <a-switch
                size="small"
                v-model="tableConfig.bordered.cell"
              ></a-switch>
            </div>
            <div class="flex align-center">
              <div class="settings-title">{{ t["外边框"] }}</div>
              <a-switch
                size="small"
                v-model="tableConfig.bordered.wrapper"
              ></a-switch>
            </div>
            <div class="flex align-center">
              <div class="settings-title">{{ t["表头边框"] }}</div>
              <a-switch
                size="small"
                v-model="tableConfig.bordered.headerCell"
              ></a-switch>
            </div>

            <a-divider margin="10px"></a-divider>

            <div class="flex align-center">
              <div class="settings-title">{{ t["表格调整"] }}</div>
              <a-switch
                size="small"
                v-model="tableConfig.columnResizable"
              ></a-switch>
            </div>
          </a-space>
        </a-card>
      </a-tab-pane>
      <a-tab-pane key="3" :title="t['分页配置']">
        <a-card :bordered="false" :body-style="{ paddingTop: '0' }">
          <a-space direction="vertical" size="small">
            <div class="flex align-center">
              <div class="settings-title">{{ t["显示跳转"] }}</div>
              <a-switch
                size="small"
                v-model="tableConfig.pagination.showJumper"
                :options="pagePositionList"
              ></a-switch>
            </div>

            <div class="flex align-center">
              <div class="settings-title">{{ t["分页大小"] }}</div>
              <a-switch
                size="small"
                v-model="tableConfig.pagination.showPageSize"
                :options="pagePositionList"
              ></a-switch>
            </div>

            <div class="flex align-center">
              <div class="settings-title">{{ t["显示总数"] }}</div>
              <a-switch
                size="small"
                v-model="tableConfig.pagination.showTotal"
                :options="pagePositionList"
              ></a-switch>
            </div>

            <div class="flex align-center">
              <div class="settings-title">{{ t["显示更多"] }}</div>
              <a-switch
                size="small"
                v-model="tableConfig.pagination.showMore"
                :options="pagePositionList"
              ></a-switch>
            </div>
            <div class="flex align-center">
              <div class="settings-title">{{ t["分页位置"] }}</div>
              <a-select
                v-model="tableConfig.pagePosition"
                :options="pagePositionList"
                style="width: 120px"
                size="mini"
              ></a-select>
            </div>
            <a-divider margin="10px" />
            <div class="flex align-center">
              <div class="settings-title">{{ t["简约"] }}</div>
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
import translate from "@/hook/useTranslate";
import { TableConfig } from "@/store/modules/form/types";
/**
 * todo:
 *
 * */
const props = defineProps<{
  tableConfig: TableConfig;
}>();
const t = translate("公共模块");
//  ["tl", "top", "tr", "bl", "bottom", "br"]
const pagePositionList = [
  {
    label: t.value["右下"],
    value: "br",
  },
  {
    label: t.value["下方"],
    value: "bottom",
  },
  {
    label: t.value["左下"],
    value: "bl",
  },
  {
    label: t.value["上面"],
    value: "top",
  },
  {
    label: t.value["左上"],
    value: "tl",
  },
  {
    label: t.value["右上"],
    value: "tr",
  },
];

const sizeOption = [
  {
    label: t.value["迷你"],
    value: "mini",
  },
  {
    label: t.value["小"],
    value: "small",
  },
  {
    label: t.value["中"],
    value: "medium",
  },
  {
    label: t.value["大"],
    value: "large",
  },
];
</script>

<style lang="scss" scoped>
.settings-title {
  width: 120px;
}
</style>
