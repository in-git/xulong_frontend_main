<template>
  <ul class="nav-list flex justify-center flex-col align-center">
    <li
      class="flex text-nowrap flex-col mb-2"
      :class="[{ 'nav-active': key == 0 }]"
      v-for="(item, key) in data"
      v-show="!item.hidden"
    >
      <div
        v-if="item.meta"
        class="flex justify-between nav-item px-4 py-2"
        @click="item.expand = !item.expand"
      >
        <div>
          <x-icon icon="house" class="mr-4"></x-icon>
          {{ item.meta.title }}
        </div>
        <x-icon icon="chevron-right" v-if="item.children?.length > 2 && !item.expand"></x-icon>
        <x-icon icon="chevron-down" v-else-if="item.children && item.expand"></x-icon>
      </div>
      <nav-tree
        v-if="item.children && item.expand && item.children.length > 2"
        :data="item.children"
        class="ml-4 mt-2"
      />
    </li>
  </ul>
</template>

<script setup lang="ts">
const props = defineProps({
  data: Array as any
});
</script>
<script lang="ts">
export default {
  name: "nav-tree"
};
</script>

<style lang="scss" scoped>
.nav-list {
  li {
    width: 100%;
    user-select: none;
    cursor: pointer;
  }
  .nav-item {
    // border-radius: $radius-lg;
    &:hover {
      background-color: rgb(70, 70, 70);
    }
  }
  .nav-active {
    background-color: #121212;
  }
}
</style>
