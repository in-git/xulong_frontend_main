<template>
  <div class="flex flex-col">
    <img
      :src="src"
      alt="image"
      :width="w"
      @error="onError"
      v-if="status && error"
      @load="load"
    />
    <div v-else>
      <img src="../../assets/images/error.svg" :width="w" alt="error" />
      <div class="text-red text-center mt-4">{{ tips }}</div>
    </div>
  </div>
</template>

<script>
export default {
  props: {
    /* 图片的宽度 */
    w: {
      type: [String, Number],
      default: () => 300,
    } /* 错误提示 */,
    tips: {
      type: String,
      default: () => "图片出了点问题",
    },
    /* 图片地址 */
    src: {
      type: String,
    },
    error: {
      type: Boolean,
      default: () => true,
    },
  },
  data() {
    return {
      status: true,
    };
  },
  methods: {
    load() {
      this.status = true;
    },
    onError() {
      console.log("error");
      this.status = false;
    },
  },
  computed: {
    comStyle() {
      return {};
    },
  },
  watch: {
    src(value) {
      console.log(value);
    },
  },
};
</script>

<style>
</style>