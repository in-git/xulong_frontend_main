<template>
  <a-input-group>
    <a-select
      :options="options"
      :style="{ width: '140px' }"
      v-model="keyword"
    />
    <a-input-search
      @search="search"
      search-button
      v-model="value"
      @keydown.enter="search"
    ></a-input-search>
  </a-input-group>
</template>

<script setup lang="ts">
import { onMounted } from "vue";
import { ref } from "vue";

const emit = defineEmits(["update:query", "ok"]);
const props = defineProps<{
  options: any[];
  query: any;
}>();

const keyword = ref("goodsName");
const queryConfig = ref();
const value = ref();
onMounted(() => {
  queryConfig.value = props.query;
});
const search = () => {
  emit("ok", queryConfig.value);
};
</script>
