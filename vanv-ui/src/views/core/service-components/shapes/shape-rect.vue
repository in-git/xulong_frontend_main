<template>
  <div>矩形配置{{id}}</div>
</template>

<script>
import { mapGetters } from 'vuex';
export default {
  name: "shape-rect",
  computed:{
    ...mapGetters(["active","id"])
  }
};
</script>

<style>
</style>