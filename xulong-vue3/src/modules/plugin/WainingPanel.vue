<template>
  <div>
    <x-panel-fullscreen :zIndex="100" fixed>
      <div class="warning-centent flex flex-col">
        <div
          class="header px-2 py-2 flex justify-between align-center text-white x-header"
        >
          <div class="text-bold">
            <x-icon name="info-circle"></x-icon>
            <span class="text-16">警告</span>
          </div>
          <div>
            <x-icon
              bg
              pointer
              light
              name="x-lg"
              @click="globalWarning(false)"
            ></x-icon>
          </div>
        </div>

        <div
          class="flex-1 text-white p-2 text-12"
          style="color: var(--warning)"
        >
          {{ content }}
        </div>

        <div class="text-right px-2 mb-2">
          <x-button warning>刷新页面</x-button>
        </div>
      </div>
    </x-panel-fullscreen>
  </div>
</template>

<script setup lang="ts">
import { globalWarning } from "./bus";
var props = defineProps({
  title: String,
  content: String,
});
</script>

<style lang="scss" scoped>
.warning-centent {
  width: 400px;
  height: 260px;
  background-color: #333;
  border-radius: $radius-small;
  border: 1px solid $warning;
  box-shadow: 0 0 125px #fca21121;
  overflow: hidden;
  .text-warning {
    color: $red;
  }
  .header {
  }
}
</style>
