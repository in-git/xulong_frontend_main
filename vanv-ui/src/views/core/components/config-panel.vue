<template>
  <div class="flex pt-6 align-center flex-wrap">
    <div v-text="title" :class="[!inline ? 'w-100 pb-2' : 'flex-1']"></div>
    <div class="flex-2">
      <slot></slot>
    </div>
  </div>
</template>

<script>
export default {
  props: {
    title: {
      type: String,
    },
    inline: {
      type: Boolean,
      default: () => true,
    },
  },
};
</script>

<style lang="scss" scoped>
</style>