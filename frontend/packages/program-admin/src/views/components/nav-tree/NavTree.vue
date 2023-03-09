<template>
  <ul class="nav-list flex justify-center flex-col align-center gr-2">
    <li
      class="flex text-nowrap flex-col"
      v-for="(item, key) in data"
      v-show="!item.hidden"
      @click.stop="selectItem(item, key)"
    >
      <div v-if="item.meta">
        <div
          class="flex justify-between nav-item px-4 py-2"
          :class="[{ 'nav-active': item.meta.title == active }]"
        >
          <div>
            <x-icon :icon="`${key}-circle`" class="mr-4"></x-icon>
            {{ item.meta.title }}
          </div>
          <x-icon icon="chevron-right" v-if="item.children?.length > 2 && !item.expand"></x-icon>
          <x-icon
            @click.stop="item.expand = !item.expand"
            icon="chevron-down"
            v-else-if="item.children?.length > 2 && item.expand"
          ></x-icon>
        </div>
      </div>
      <nav-tree
        v-if="item.children && item.expand && item.children.length > 2"
        :data="item.children"
        class="px-4 mt-2 sub-items py-2"
      />
    </li>
  </ul>
</template>

<script setup lang="ts">
const active = ref();
const props = defineProps({
  data: Array as any
});

const closeAll = (arr: Array<any>, target: any) => {
  arr.filter((item) => {
    item.expand = false;
  });
  target.expand = true;
};
/**
 * todo: 选择一项树形结构
 *
 * */
const selectItem = (item: any, key: number) => {
  // closeAll(props.data);
  closeAll(props.data, item);
  active.value = item.meta.title;
};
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
    border-radius: 4px;
  }
  .nav-item {
    border-radius: 4px;
    color: #aaa;
    &:hover {
      background-color: rgb(70, 70, 70);
      color: white !important;
    }
  }
  .nav-active {
    background-color: #121212 !important;
    color: white;
  }
  .sub-items {
    border-radius: 4px;
    background-color: #3f3f3f;
  }
}
</style>
