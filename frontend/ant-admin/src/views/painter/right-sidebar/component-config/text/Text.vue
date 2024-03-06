<template>
  <div v-if="currentComponent">
    <a-card title="Text Config" :bordered="false">
      <div class="flex gc-4">
        <a-input
          placeholder="Please input text"
          v-model:value="currentComponent.text"
          allow-clear
        ></a-input>

        <a-popover trigger="click" placement="bottomLeft">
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
            ></a-textarea>
          </template>
        </a-popover>
      </div>
      <a-divider class="my-16"></a-divider>
      <a-flex justify="space-between">
        <div>Background Color</div>
        <ColorPicker v-model="currentComponent.backgroundColor"></ColorPicker>
      </a-flex>
      <a-divider class="my-16"></a-divider>
      <a-flex justify="space-between">
        <div>Text Color</div>
        <ColorPicker v-model="currentComponent.color"></ColorPicker>
      </a-flex>
      <a-divider class="my-16"></a-divider>
      <a-flex justify="space-between">
        <div>Text Position</div>
        <Grid v-model="currentComponent.textPosition"></Grid>
      </a-flex>
      <a-divider class="my-16"></a-divider>
      <a-flex justify="space-between">
        <div>Text Position</div>
        <StyleVue></StyleVue>
      </a-flex>
    </a-card>
  </div>
</template>

<script setup lang="ts">
import ColorPicker from '@/views/components/color-picker/ColorPicker.vue';
import { currentComponent } from '@/views/painter/data/components';
import Grid from './Grid.vue';
import StyleVue from './Style.vue';

const inputMode = ref(false);
</script>

<style lang="scss" scoped>
::v-deep(.ant-card) {
  box-shadow: none;
}
</style>
