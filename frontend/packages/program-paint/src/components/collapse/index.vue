<template>
  <div class="x-collapse mb-16 pb-8">
    <div
      class="flex justify-between header mb-12 align-center"
      @click="show = !show"
    >
      <span>
        <x-icon :name="icon" v-if="icon"></x-icon>
        <span :class="[{ active: show }, 'text-12']">{{ title }}</span>
      </span>
      <!-- <x-icon name="plus" size="24px" class="cursor-pointer" :rotate="show ? 45 : 0" bg></x-icon> -->
      <x-switch-icon
        size="24px"
        on="dash"
        off="plus"
        class="cursor-pointer"
        :value="show"
      ></x-switch-icon>
    </div>
    <!--  -->
    <div v-if="show" class="py-8">
      <slot></slot>
    </div>
  </div>
</template>

<script lang="ts" setup>
import { onMounted, ref } from "vue";

const show = ref();
onMounted(() => {
  show.value = props.expand;
});
var props = defineProps({
  title: String,
  icon: String,
  expand: {
    type: Boolean,
    default: false,
  },
});
</script>
<script lang="ts">
export default {
  name: "x-collapse",
};
</script>

<style lang="scss" scoped>
.x-collapse {
  border-bottom: 1px solid #eee;
  .active {
    font-weight: 600;
  }
}
</style>
