<template>
  <div v-if="currentComponent">
    <a-card title="Text Config" :bordered="false">
      <div class="flex gc-4">
        <a-input
          placeholder="Please input text"
          v-model:value="currentComponent.text"
          allow-clear
          @change="addToHistory('Change text config')"
        ></a-input>

        <a-popover trigger="click" placement="bottomLeft" title="Textarea">
          <a-button @click="inputMode = !inputMode">
            <DownOutlined />
          </a-button>
          <template #content>
            <a-textarea
              :autoSize="{
                minRows: 4,
              }"
              style="min-width: 326px"
              placeholder="Please input text"
              v-model:value="currentComponent.text"
              allow-clear
              @change="addToHistory('Change text config')"
            ></a-textarea>
          </template>
        </a-popover>
        <div class="flex">
          <a-input-number
            v-model:value="currentComponent.fontSize"
            style="width: 100px"
            :min="12"
            @change="addToHistory('Change text config')"
            class="mx-0"
          ></a-input-number>
          <a-tag class="mx-0" :bordered="false">px</a-tag>
        </div>
      </div>
      <a-divider class="my-16"></a-divider>
      <a-flex justify="space-between">
        <div>Font family</div>
        <a-select style="width: 120px" v-model="currentComponent.fontFamily"></a-select>
      </a-flex>
      <a-divider class="my-16"></a-divider>
      <a-flex justify="space-between">
        <div>Background Color</div>
        <ColorPicker
          @change="addToHistory('Change text config')"
          v-model="currentComponent.backgroundColor"
        ></ColorPicker>
      </a-flex>
      <a-divider class="my-16"></a-divider>
      <a-flex justify="space-between">
        <div>Text Color</div>
        <ColorPicker
          @change="addToHistory('Change text config')"
          v-model="currentComponent.color"
        ></ColorPicker>
      </a-flex>
      <a-divider class="my-16"></a-divider>
      <a-flex justify="space-between">
        <div>Text Position</div>
        <GridVue
          :options="textPositionOptions"
          @change="addToHistory('Change text config')"
          v-model="currentComponent.textPosition"
        ></GridVue>
      </a-flex>
      <a-divider class="my-16"></a-divider>
      <a-flex justify="space-between">
        <div>Text Style</div>
        <StyleVue></StyleVue>
      </a-flex>
    </a-card>
    <Decimals v-if="currentComponent.type === 'd-text' && currentComponent.fieldType === '1'" />
  </div>
</template>

<script setup lang="ts">
import GridVue from '@/components/grid/Grid.vue';
import ColorPicker from '@/views/components/color-picker/ColorPicker.vue';
import { currentComponent } from '@/views/painter/data/components';
import { addToHistory } from '@/views/painter/data/redo';
import { textPositionOptions } from './data';
import Decimals from './Decimals.vue';
import StyleVue from './Style.vue';

const inputMode = ref(false);
console.log(currentComponent.value);
</script>

<style lang="scss" scoped>
::v-deep(.ant-card) {
  box-shadow: none;
}
</style>
