<template>
  <div>
    <div class="text-bold" v-text="title"></div>
    <div class="">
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
  },
};
</script>

<style>
</style>