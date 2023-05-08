<template>
  <ul class="icon-list gc-4 flex flex-1">
    <li
      class="inline-flex flex-s"
      v-for="item in iconList"
      @click="item.event"
    >
      <a-tooltip :content="item.desc">
        <i :class="['bi', `bi-${item.icon}`]"></i>
      </a-tooltip>
    </li>
  </ul>
</template>

<script setup lang="ts">
const props = defineProps({
  iconList: Array as any,
  bg: {
    type: String,
    default: "var(--primary)",
  },
});
</script>

<style lang="scss" scoped>
ul.icon-list {
  li {
    width: 32px;
    height: 32px;
    background-color: #eee;
    border-radius: 4px;
    cursor: pointer;
    &:hover {
      background-color: v-bind(bg);
      color: white;
    }
  }
}
</style>
