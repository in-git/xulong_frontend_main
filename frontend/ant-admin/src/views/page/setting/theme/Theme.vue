<template>
  <div class="theme p-4">
    <a-space direction="vertical" class="w-100">
      <a-card>
        <div>Theme config</div>
        <a-divider class="my-18"></a-divider>
        <div class="color-palette">
          <ul class="flex gc-4">
            <li
              class="flex flex-s align-center"
              v-for="(item, key) in colorList"
              :key="key"
              :style="{ background: item }"
              @click="selectItem(item)"
              :class="{ active: item === store.$state.theme }"
            >
              <CheckCircleFilled v-if="item === store.$state.theme" />
            </li>
            <a-divider type="vertical" class="h-100" :style="{ color: store.$state.theme }">
              <label class="flex flex-s gc-4">
                自定义
                <input type="color" v-model="store.$state.theme" @change="setTheme" />
              </label>
            </a-divider>
          </ul>
        </div>
      </a-card>
      <Size
        v-model="store.$state.size"
        title="Component size"
        @change="value => (store.$state.size = value)"
      ></Size>

      <a-card>
        <a-flex class="w-100" justify="space-between">
          <div>Text direction</div>
          <div>
            <a-radio-group v-model:value="store.$state.direction">
              <a-radio value="ltr">LTR</a-radio>
              <a-radio value="rtl">RTL</a-radio>
            </a-radio-group>
          </div>
        </a-flex>
      </a-card>

      <a-card>
        <a-flex class="w-100" justify="space-between">
          <div>Wave</div>
          <a-switch
            v-model:checked="store.$state.wave"
            checked-children="开"
            un-checked-children="关"
          ></a-switch>
        </a-flex>
      </a-card>

      <a-card>
        <a-flex class="w-100" justify="space-between">
          <div>虚拟滚动</div>
          <a-switch
            v-model:checked="store.$state.virtual"
            checked-children="开"
            un-checked-children="关"
          ></a-switch>
        </a-flex>
      </a-card>

      <a-card>
        <a-flex class="w-100" justify="space-between">
          <div>移除按钮中的空格</div>
          <a-flex :gap="8" :align="'center'">
            <a-switch
              v-model:checked="store.$state.autoInsertSpaceInButton"
              checked-children="开"
              un-checked-children="关"
            ></a-switch>
            <a-divider type="vertical"></a-divider>
            <a-tooltip title="仅当只有两个字的时候生效">
              <a-button>预览</a-button>
            </a-tooltip>
          </a-flex>
        </a-flex>
      </a-card>

      <a-card>
        <a-flex class="w-100" justify="space-between">
          <div>菜单背景颜色</div>
          <ul class="background">
            <li v-for="item in darkMode" @click="store.$state.menuBackground = item">
              <CheckCircleFilled v-if="store.$state.menuBackground === item" />
            </li>
          </ul>
        </a-flex>
      </a-card>
    </a-space>
  </div>
</template>

<script setup lang="ts">
import { pageStore } from '@/store/page/utils';
import { CheckCircleFilled } from '@ant-design/icons-vue';
import { useCssVar } from '@vueuse/core';
import Size from '../../components/size/Size.vue';

const darkMode: Array<'light' | 'dark'> = ['light', 'dark'];
const colorList = ['#AD2AFD', '#FDB52A', '#09B678', '#3785FA', '#E82626', '#C6C6C6', '#131313'];

const store = pageStore();

const selectItem = (item: string) => {
  store.$state.theme = item;
  const color = useCssVar('--primary', document.body);
  color.value = item;
};
const setTheme = () => {
  const color = useCssVar('--primary', document.body);
  color.value = store.$state.theme;
};
</script>

<style lang="scss" scoped>
@import './index.scss';
</style>
