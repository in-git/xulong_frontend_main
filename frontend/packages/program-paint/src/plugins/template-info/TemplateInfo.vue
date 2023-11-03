<template>
  <div v-if="templateInfoConfig.show" v-draggable="true" class="template-info">
    <div
      v-if="templateInfoConfig.loading"
      class="w-100 h-100"
      style="height: 300px"
    ></div>
    <div v-else>
      <div
        v-if="templateInfoConfig.show"
        data-drag
        class="title px-16 py-8 text-bold text-16 border-bottom flex align-center justify-between"
      >
        <div>
          <span>{{ templateInfoConfig.title }}</span>
          <span class="tags ml-2">
            {{ templateInfoConfig.desc.resolutionDesc }}
          </span>
        </div>
        <x-icon
          name="x-lg"
          bg
          pointer
          @click="templateInfoConfig.show = false"
        ></x-icon>
      </div>
      <div class="px-16 image my-4 flex flex-s">
        <img :src="templateInfoConfig.image" />
      </div>
      <hr />
      <div class="px-16 actions flex justify-right">
        <a-button size="mini" primary @click="editTemplate">
          <IconEdit />
        </a-button>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
  import { shapeList as List } from '@/data/bus/shapes';
  import { stageConfig } from '@/data/bus/stage';
  import XIcon from '@/components/icons/index.vue';
  import { templateInfoConfig } from '.';
  /**
   * 注释: 编辑模板
   *
   * */
  const editTemplate = () => {
    const { templateData } = templateInfoConfig.info;
    try {
      const { templateList, stage, shapeList } = JSON.parse(templateData);
      List.value = templateList || shapeList;
      stageConfig.value = stage;
      templateInfoConfig.show = false;
      stageConfig.value.id = templateInfoConfig.info.templateId;
      stageConfig.value.name = templateInfoConfig.title;
    } catch (error) {
      console.log('出了点错', error);
    }
  };
</script>

<style lang="scss" scoped>
  .template-info {
    left: 20%;
    position: fixed;
    background-color: white;
    border: 1px solid #eee;
    box-shadow: $shadow;
    top: 120px;
    width: 400px;
    z-index: 40;
    white-space: initial;
    border-radius: $radius-small;
    .image {
      width: 100%;
      height: 180px;

      img {
        width: 80%;
        object-fit: contain;
        height: 100%;
      }
    }
    .actions {
      padding: 10px 0;
      .icon-item {
        background-color: #f8f8f8;
        padding: 4px 16px;
        border-radius: $radius-small;
      }
    }
    .tags {
      background-color: #333;
      color: white;
      border-radius: 2px;
      padding: 0 6px;
      line-height: 14px;
      font-size: 12px;
    }
  }
</style>
