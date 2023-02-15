<template>
  <view class="x-container ">
    <uni-nav-bar
      :left-icon="showLeftIcon ? 'left' : ''"
      right-icon="home"
      @clickRight="goHome"
      :title="title"
      @clickLeft="clickLeft"
      @clickTitle="goHome"
    />
    <slot></slot>
  </view>
</template>

<script>
export default {
  name: "x-container",
  props: {
    title: {
      type: String,
    },
    showLeftIcon: {
      type: Boolean,
      default: true,
    },
  },
  data() {
    return {};
  },
  methods: {
    goHome() {
      uni.navigateTo({
        url: "/pages/home/home",
      });
    },
    clickLeft() {
      uni.navigateBack(1);
    },
  },
};
</script>

<style lang="scss" scoped>
.x-container {
  min-height: 100vh;
  background-color: #e3e3e3;
  font-size: 24rpx;
  position: sticky;
  margin-top: 40rpx;
  font-size: 14px;
  top: 0;
  z-index: 100;
  *{
    box-sizing: border-box;
  }
}
</style>
