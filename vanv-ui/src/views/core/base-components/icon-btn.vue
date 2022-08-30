<template>
  <div class="inline-block">
    <i class="fa" :class="[`fa-${icon}`]"></i>
  </div>
</template>

<script>
export default {
  name: "icon-btn",
  props: {
    icon: {
      type: String,
    },
  },
};
</script>

<style>
</style>