<template>
  <div class="flex">
    <a-input-search
      @search="search"
      search-button
      v-model="queryConfig.goodsName"
      @keydown.enter="search"
    ></a-input-search>
  </div>
</template>

<script setup lang="ts">
import { ref } from "vue";

const emit = defineEmits(["update:query", "ok", "resetQuery"]);
const queryConfig = ref({
  goodsName: "",
});
const props = defineProps<{
  query: any;
}>();
queryConfig.value = props.query;

/**
 * todo:
 *
 * */
const search = () => {
  emit("ok", queryConfig.value);
};

/**
 * todo:
 *
 * */
const reset = () => {
  queryConfig.value = {
    goodsName: "",
  };
};
</script>

<style lang="scss" scoped></style>
