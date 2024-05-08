<template>
  <div class="flex-1 welcome flex flex-col">
    <h1 class="text-32 mb-16 flex align-center gc-8">
      <img :src="logo" width="48" alt="" />
      ESL Management System
    </h1>
    <div class="flex flex-1 video">
      <video muted autoplay loop>
        <source
          src="https://cn-sunlux-esltop.oss-cn-qingdao.aliyuncs.com/Cover.mp4"
          type="video/mp4"
        />
      </video>
    </div>
  </div>
</template>

<script setup lang="ts">
import logo from '@/assets/favicon-lg.png';
</script>

<style lang="scss" scoped>
.welcome {
  height: 100%;
  background-color: #00000067;
  overflow: hidden;
  height: 600px;
  border-radius: 4px;
  max-width: 800px;
  padding: 12px;
  min-width: 600px;
  h1 {
    color: white;
    border-bottom: 2px solid #4d4d4d;
    padding-bottom: 12px;
  }
  .video {
    background-color: #e6e6e648;
    border-radius: 12px;
  }
  video {
    height: 100%;
    object-fit: fill;
    padding: 12px;
    width: 100%;
    border-radius: 12px;
  }
}
</style>
