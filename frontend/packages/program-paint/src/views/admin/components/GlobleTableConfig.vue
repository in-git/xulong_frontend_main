<!-- eslint-disable vue/no-mutating-props -->
<template>
  <div>
    <a-tabs default-active-key="1" style="width: 350px">
      <a-tab-pane key="1" :title="t['基本配置']">
        <a-card :bordered="false" :body-style="{ paddingTop: '0' }">
          <a-space fill direction="vertical" size="small">
            <div class="flex align-center">
              <div class="settings-title">{{ t['斑马线'] }}</div>
              <a-switch v-model="tableConfig.stripe" size="small"></a-switch>
            </div>

            <div class="flex align-center">
              <div class="settings-title">{{ t['鼠标滑过'] }}</div>
              <a-switch v-model="tableConfig.hoverable" size="small"></a-switch>
            </div>

            <div class="flex align-center">
              <div class="settings-title">{{ t['显示表头'] }}</div>
              <a-switch
                v-model="tableConfig.showHeader"
                size="small"
              ></a-switch>
            </div>

            <div class="flex align-center">
              <div class="settings-title">{{ t['尺寸'] }}</div>
              <a-select
                v-model="tableConfig.size"
                type="button"
                size="mini"
                style="width: 120px"
                :options="sizeOption"
              >
              </a-select>
            </div>

            <div class="flex align-center">
              <div class="settings-title">{{ t['表格高度'] }}</div>
              <a-input-number
                v-model="tableConfig.height"
                size="mini"
                style="width: 120px"
              ></a-input-number>
            </div>
          </a-space>
        </a-card>
      </a-tab-pane>
      <a-tab-pane key="2" :title="t['边框配置']">
        <a-card :bordered="false" :body-style="{ paddingTop: '0' }">
          <a-space fill direction="vertical" size="small">
            <div class="flex align-center">
              <div class="settings-title">{{ t['内边框'] }}</div>
              <a-switch
                v-model="tableConfig.bordered.cell"
                size="small"
              ></a-switch>
            </div>
            <div class="flex align-center">
              <div class="settings-title">{{ t['外边框'] }}</div>
              <a-switch
                v-model="tableConfig.bordered.wrapper"
                size="small"
              ></a-switch>
            </div>
            <div class="flex align-center">
              <div class="settings-title">{{ t['表头边框'] }}</div>
              <a-switch
                v-model="tableConfig.bordered.headerCell"
                size="small"
              ></a-switch>
            </div>

            <a-divider margin="10px"></a-divider>

            <div class="flex align-center">
              <div class="settings-title">{{ t['表格调整'] }}</div>
              <a-switch
                v-model="tableConfig.columnResizable"
                size="small"
              ></a-switch>
            </div>
          </a-space>
        </a-card>
      </a-tab-pane>
      <a-tab-pane key="3" :title="t['分页配置']">
        <a-card :bordered="false" :body-style="{ paddingTop: '0' }">
          <a-space direction="vertical" size="small">
            <div class="flex align-center">
              <div class="settings-title">{{ t['显示跳转'] }}</div>
              <a-switch
                v-model="tableConfig.pagination.showJumper"
                size="small"
                :options="pagePositionList"
              ></a-switch>
            </div>

            <div class="flex align-center">
              <div class="settings-title">{{ t['分页大小'] }}</div>
              <a-switch
                v-model="tableConfig.pagination.showPageSize"
                size="small"
                :options="pagePositionList"
              ></a-switch>
            </div>

            <div class="flex align-center">
              <div class="settings-title">{{ t['显示总数'] }}</div>
              <a-switch
                v-model="tableConfig.pagination.showTotal"
                size="small"
                :options="pagePositionList"
              ></a-switch>
            </div>

            <div class="flex align-center">
              <div class="settings-title">{{ t['显示更多'] }}</div>
              <a-switch
                v-model="tableConfig.pagination.showMore"
                size="small"
                :options="pagePositionList"
              ></a-switch>
            </div>
            <div class="flex align-center">
              <div class="settings-title">{{ t['分页位置'] }}</div>
              <a-select
                v-model="tableConfig.pagePosition"
                :options="pagePositionList"
                style="width: 120px"
                size="mini"
              ></a-select>
            </div>
            <a-divider margin="10px" />
            <div class="flex align-center">
              <div class="settings-title">{{ t['简约'] }}</div>
              <a-switch
                v-model="tableConfig.pagination.simple"
                size="small"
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
  import translate from '@/hook/useTranslate';

  defineProps<{
    tableConfig: any;
  }>();
  const t = translate('公共模块');
  //  ["tl", "top", "tr", "bl", "bottom", "br"]
  const pagePositionList = [
    {
      label: t.value['右下'],
      value: 'br',
    },
    {
      label: t.value['下方'],
      value: 'bottom',
    },
    {
      label: t.value['左下'],
      value: 'bl',
    },
    {
      label: t.value['上面'],
      value: 'top',
    },
    {
      label: t.value['左上'],
      value: 'tl',
    },
    {
      label: t.value['右上'],
      value: 'tr',
    },
  ];

  const sizeOption = [
    {
      label: t.value['迷你'],
      value: 'mini',
    },
    {
      label: t.value['小'],
      value: 'small',
    },
    {
      label: t.value['中'],
      value: 'medium',
    },
    {
      label: t.value['大'],
      value: 'large',
    },
  ];
</script>

<style lang="scss" scoped>
  .settings-title {
    width: 120px;
  }
</style>
