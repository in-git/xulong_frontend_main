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
          <x-icon name="exclamation-triangle-fill"></x-icon>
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
      <div class="px-2 content flex-1">
        <div class="text-12 mb-2 text-999">系统遇到一些问题</div>
        {{ httpWarningConfig.content }}
      </div>
      <hr />
      <div class="pb-2 px-2 flex justify-between">
        <x-button text>
          <x-icon name="arrow-repeat" color="white"></x-icon>
          <span>刷新页面</span>
        </x-button>
        <x-button link>继续访问 </x-button>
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
</script>

<style lang="scss" scoped>
.http-warning {
  background-color: #333;
  width: 300px;
  height: 200px;
  position: absolute;
  border: 1px solid $warning;
  border-top-left-radius: $radius-small;
  .content {
    color: $warning;
  }
}
</style>
