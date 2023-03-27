<template>
  <div
    class="fixed fullscreen flex flex-s"
    v-if="httpWarningConfig.show"
    @click.self="httpWarningConfig.show = false"
  >
    <div
      class="http-warning mask flex flex-col"
      v-draggable="true"
      :class="[klass]"
    >
      <div
        class="border-bottom flex justify-between align-center p-2"
        data-drag
      >
        <div class="text-white">
          <x-icon color="#fca311" name="exclamation-triangle-fill"></x-icon>
          {{ httpWarningConfig.title }}
        </div>
        <div>
          <x-icon
            bg
            pointer
            color="white"
            light
            name="x-lg"
            @click="httpWarningConfig.show = false"
          ></x-icon>
        </div>
      </div>
      <br />
      <div class="px-16 content flex-1">
        <div class="text-12 mb-2 text-999">系统遇到一些问题</div>
        <div>
          <div
            v-for="(item, key) in httpWarningConfig.content"
            class="mb-2 flex align-center"
          >
            <div style="width: 100px" class="text-12">{{ key }}</div>
            <div class="warning-text text-12">{{ item }}</div>
          </div>
        </div>
      </div>
      <hr />
      <div class="pb-8 px-16 flex justify-between">
        <x-button text @click="reload">
          <x-icon name="arrow-repeat" color="white"></x-icon>
          <span class="text-12">刷新页面</span>
        </x-button>
        <x-button link @click="httpWarningConfig.show = false"
          >继续访问
        </x-button>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { filterBoolean } from "@/utils/utils";
import { computed } from "vue";
import { httpWarningConfig } from ".";
const props = defineProps({
  mask: {
    type: Boolean,
    default: true,
  },
});
const klass = computed(() => {
  return [filterBoolean(props.mask, "mask")];
});

/**
 * todo: 刷新页面
 *
 * */
const reload = () => {
  location.reload();
};
</script>

<style lang="scss" scoped>
.http-warning {
  background-color: #333;
  width: 300px;
  position: absolute;
  border: 1px solid #ff8c61;
  border-top-width: 4px;
  border-top-left-radius: $radius-small;
  color: white;
  font-size: 12px;
  max-height: 500px;
  overflow-y: auto;
  border-radius: 4px;
  .warning-text {
    background-color: #ff8c61;
    line-height: 16px;
    border-radius: 2px;
    padding: 4px;
    width: 100%;
  }
}
</style>
