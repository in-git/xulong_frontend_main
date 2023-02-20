<template>
  <div class="content-shortcut px-4">
    <ul class="flex gc-4 justify-between align-center">
      <li v-for="item in 4">
        <x-icon name="square" size="18px"></x-icon>
      </li>
      <x-div minH="20px" w="2px" h="100%" bg="#eee"></x-div>
      <li>
        <div>
          <x-icon name="trash"></x-icon>
        </div>
      </li>
    </ul>
  </div>
</template>

<script setup lang="ts">


</script>

<style lang="scss" scoped>
.content-shortcut {
  position: absolute;
  bottom: 60px;
  left: 50%;
  transform: translateX(-50%);
  background-color: white;
  border: 1px solid #eee;
  line-height: 48px;
  border-radius: 24px;
  li {
    text-align: center;
    width: 40px;
  }
}
</style>
