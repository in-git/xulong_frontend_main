<template>
  <div class="template-info" v-draggable="true" v-if="templateInfoConfig.show">
    <div
      v-loading="templateInfoConfig.loading"
      v-if="templateInfoConfig.loading"
      class="w-100 h-100"
      style="height: 300px"
    ></div>
    <div v-else>
      <div
        v-if="templateInfoConfig.show"
        data-drag
        class="title px-16 py-4 text-bold text-16 border-bottom flex align-center justify-between"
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
        <img :src="templateInfoConfig.image" alt="" />
      </div>
      <hr />
      <div class="px-16 actions flex justify-between align-center">
        <div class="flex gc-2">
          <div class="relative">
            <div
              class="icon-item flex gc-2 cursor-pointer"
              @click="templateInfoConfig.showDropdown = true"
            >
              <x-icon pointer name="info-circle" size="16px"></x-icon>
              <!-- 下拉信息菜单 -->
            </div>

            <ul class="dropdown" v-if="templateInfoConfig.showDropdown">
              <li>
                <span class="text-14 text-bold">
                  {{ templateInfoConfig.info.templateName }}
                </span>
                <div>
                  <x-icon
                    @click="templateInfoConfig.showDropdown = false"
                    bg
                    light
                    pointer
                    name="x-lg"
                  ></x-icon>
                </div>
              </li>
              <hr />
              <li v-for="item in infoMap">
                <div class="text-eee">{{ item.text }}</div>
                <div>{{ templateInfoConfig.desc[item.key] }}</div>
              </li>
            </ul>
          </div>
        </div>

        <div>
          <x-button primary @click="editTemplate">编辑模板</x-button>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { shapeList as List } from "@/data/bus/shapes";
import { stageConfig } from "@/data/bus/stage";
import { ref } from "vue";
import { templateInfoConfig } from ".";
// 价签信息对照表
let infoMap = ref([
  {
    key: "templateColor",
    text: "价签颜色",
  },
  {
    key: "resolutionWidth",
    text: "价签宽度",
  },
  {
    key: "resolutionHeight",
    text: "价签高度",
  },
  {
    key: "resolutionDesc",
    text: "价签尺寸",
  },
]);

/**
 * todo: 编辑模板
 *
 * */
const editTemplate = () => {
  var { templateData } = templateInfoConfig.info;
  try {
    var { templateList, stage, shapeList } = JSON.parse(templateData);
    List.value = templateList || shapeList;
    stageConfig.value = stage;
    templateInfoConfig.show = false;
    stageConfig.value.id = templateInfoConfig.info.templateId;
  } catch (error) {
    console.log("出了点错", error);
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
  .content {
    background-color: white;
    height: fit-content;
  }
  .image {
    width: 100%;
    height: 180px;

    img {
      width: 80%;
      object-fit: contain;
      height: 100%;
    }
  }
  .dropdown {
    background-color: #333;
    color: white;
    position: absolute;
    top: calc(100% + 10px);
    left: 0;
    border-radius: $radius-small;
    align-items: center;
    width: 200px;
    padding: 10px;
    li {
      display: flex;
      justify-content: space-between;
      align-content: center;
      line-height: 24px;
      div {
        font-size: 12px;
      }
      & div:first-child {
        color: #aaa;
      }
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
