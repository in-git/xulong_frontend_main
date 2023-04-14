<template>
  <div class="preview flex flex-s">
    <a-image
      :src="image"
      alt="没有图片或者加载失败"
    >
    </a-image>
  </div>
</template>

<script setup lang="ts">
import { computed } from "vue";
import { form } from "./form";

const image = computed(() => {
  return form.value.imgSrc;
});
</script>

<style lang="scss" scoped>
.preview {
  min-width: 600px;
  background-color: white;
}
</style>
