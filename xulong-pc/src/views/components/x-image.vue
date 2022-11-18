<template>
  <div class="flex flex-col relative">
    <img
      :src="comSrc"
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
    /* 加载错误 */
    error: {
      type: Boolean,
      default: () => true,
    },
  },
  data() {
    return {
      /* 错误/正确加载的状态切换 */
      status: true,
    };
  },
  methods: {
    load() {
      this.status = true;
    },
    /* 图片加载出错 */
    onError() {
      this.status = false;
    },
  },
  computed: {
    comSrc() {
      if (!this.src) {
        this.onError();
        return undefined;
      }
      return this.src;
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