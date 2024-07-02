<template>
  <a-modal
    v-model:visible="show"
    :body-style="{ padding: '8px' }"
    hide-title
    fullscreen
    popup-container=".draw"
    :footer="false"
  >
    <div class="modal-title">
      <div>{{ title }}</div>
      <div class="close" @click="emit('update:visible', false)">
        <a-button shape="round">
          <IconClose />
        </a-button>
      </div>
    </div>
    <div class="modal-content">
      <slot></slot>
    </div>
  </a-modal>
</template>

<script setup lang="ts">
import { IconClose } from "@arco-design/web-vue/es/icon";
import { ref, watch } from "vue";

const show = ref(false);

const emit = defineEmits(["update:visible"]);
const props = defineProps<{
  title: string;
  visible: boolean;
}>();

watch(
  props,
  () => {
    show.value = props.visible;
  },
  {
    deep: true,
    immediate: true
  }
);
</script>

<style lang="scss" scoped>
$hh: 32px;
.modal-title {
  display: flex;
  justify-content: space-between;
  align-items: center;
  height: $hh;
}
.modal-content {
  height: calc(100% - $hh);
}
</style>
