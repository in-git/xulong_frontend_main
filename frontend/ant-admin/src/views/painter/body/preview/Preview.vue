<template>
  <div class="preview">
    <Icon @on-click="preview" tips="Preview image" color="var(--primary)">
      <span class="text-12 mr-8">Preview</span>
      <EyeFilled />
      <template #dropdown>
        <Transition name="slide-down">
          <div class="preview-container flex flex-col" ref="dropdownRef" v-if="visible">
            <div class="core-head px-12 py-4">
              <div>Preview</div>
              <Icon @on-click="visible = false">
                <CloseOutlined />
              </Icon>
            </div>
            <div class="image flex flex-s flex-1">
              <a-image :src="image" class="w-100 h-100"></a-image>
            </div>
            <div class="optional px-8 py-4 flex justify-right">
              <Icon size="12px" color="var(--primary)">
                Download
                <DownloadOutlined class="ml-4" />
              </Icon>
            </div>
          </div>
        </Transition>
      </template>
    </Icon>
  </div>
</template>

<script setup lang="ts">
import Icon from '@/components/icon/Icon.vue';
import { EyeFilled } from '@ant-design/icons-vue';
import { useCloned } from '@vueuse/core';
import { screenList } from '../../data/components';
import { stageConfig } from '../../data/stage';

const image = ref<string>(
  'https://cn-sunlux-esltop.oss-cn-qingdao.aliyuncs.com/upload/tag/3100020032074957.bmp',
);
const visible = ref(false);
const dropdownRef = ref();

const preview = async () => {
  visible.value = true;
  stageConfig.value.components = useCloned(screenList.value).cloned.value;
  // const { data } = await previewTpl(stageConfig.value);
  // image.value = data.data || '';
};
</script>

<style lang="scss" scoped>
.preview-container {
  top: 100%;
  width: 600px;
  height: 400px;
  right: 0;
  border: 1px solid #eee;
  border-radius: var(--radius);
  box-shadow: 0 6px 16px 0 #0404040f;
  background: white;
  position: absolute;
  .core-head {
    background: #ececec;
    height: 42px;
  }
  .image {
    background-color: #0c110f;
  }
  .optional {
    background: white;
  }
}
</style>
