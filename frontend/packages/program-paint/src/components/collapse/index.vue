<template>
  <div class="x-collapse mb-16">
    <div
      class="flex justify-between header mb-8 align-center"
      @click="show = !show"
    >
      <span>
        <span :class="[{ active: show }, 'text-12']">{{ title }}</span>
      </span>
      <icon-plus v-if="!show"></icon-plus>
      <icon-minus v-else></icon-minus>
    </div>
    <!--  -->
    <div v-if="show" class="py-8">
      <slot></slot>
    </div>
  </div>
</template>

<script lang="ts" setup>
  import { onMounted, ref } from 'vue';
  // eslint-disable-next-line vars-on-top
  const props = defineProps({
    title: String,
    icon: String,
    expand: {
      type: Boolean,
      default: false,
    },
  });
  const show = ref();
  onMounted(() => {
    show.value = props.expand;
  });
</script>

<style lang="scss" scoped>
  .x-collapse {
    border-bottom: 1px solid #eee;
    .active {
      font-weight: 600;
    }
  }
</style>
