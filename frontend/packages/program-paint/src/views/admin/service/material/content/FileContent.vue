<template>
  <Transition name="slide">
    <div v-if="show" class="flex flex-col">
      <div v-draggable class="file-content flex gr-4 flex-col">
        <div class="flex justify-between core-head px-8 align-center" data-drag>
          <div>打开文件</div>
          <a-button type="text" @click="close">
            <IconClose />
          </a-button>
        </div>
        <div class="p-8 flex-1 file">
          <template v-if="type === 'image'">
            <img :src="src" class="w-100" />
          </template>
          <template v-if="type === 'video'">
            <video class="w-100 h-100" :src="src" controls></video>
          </template>
        </div>
      </div>
    </div>
  </Transition>
</template>

<script setup lang="ts">
const emit = defineEmits(["update:show"]);
defineProps<{
  type: "video" | "image" | string;
  src: string;
  show: boolean;
}>();
const close = () => {
  emit("update:show", false);
};
</script>

<style lang="scss" scoped>
.file-content {
  position: absolute;
  width: 600px;
  height: 400px;
  box-shadow: 0 0 15px gray;
  //   filter: drop-shadow(0 0 25px gray);
  border-radius: 4px;
  background-color: #fff;
  .core-head {
    line-height: 48px;
    border-bottom: 1px solid var(--color-neutral-3);
  }
  .file {
    overflow: auto;
  }
}
</style>
