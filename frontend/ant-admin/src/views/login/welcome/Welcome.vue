<template>
  <div class="flex-1 welcome flex flex-col">
    <h1 class="text-32">ESL Management System</h1>
    <div class="flex flex-1">
      <video muted autoplay loop>
        <source
          src="https://esltop.oss-cn-shenzhen.aliyuncs.com/%E7%A4%BA%E4%BE%8B%E8%A7%86%E9%A2%91.mp4"
          type="video/mp4"
        />
      </video>
    </div>
  </div>
</template>

<script setup lang="ts"></script>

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
  }
  video {
    width: 100%;
    height: 100%;
  }
}
</style>
