<template>
  <div class="preview flex flex-s">
    <a-image src="" width="600px" height="400px">
      <template
        #empty
        alt="This is a picture of humans eating ice cream. The humans on the screen are very happy just now. The ice cream is green, it seems to be flavored with matcha. The gender of the human is unknown. It has very long hair and the human hair is brown."
      >
        暂无图片
      </template>
    </a-image>
  </div>
</template>

<script setup lang="ts"></script>

<style lang="scss" scoped>
.preview {
  min-width: 600px;
  background-color: white;
}
</style>
