<template>
  <Draggable :w="600" :h="400" title="个人中心" @close="close">
    <div class="profile">
      Lorem ipsum dolor sit amet consectetur adipisicing elit. Facere id distinctio praesentium
      ratione quos, error voluptatum est obcaecati tenetur quo odit similique deserunt rerum
      adipisci laboriosam iste eum ipsa voluptatibus?
    </div>
  </Draggable>
</template>

<script setup lang="ts">
import Draggable from '@/components/draggable/Draggable.vue';

const close = () => {};
</script>

<style lang="scss" scoped>
.profile {
  position: absolute;
  width: 600px;
  height: 100%;
  background: white;
}
</style>
