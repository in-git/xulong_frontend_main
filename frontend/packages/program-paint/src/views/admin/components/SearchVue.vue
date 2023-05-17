<template>
  <a-input-search
    @search="search"
    search-button
    v-model="value"
    @keydown.enter="search"
  ></a-input-search>
</template>

<script setup lang="ts">
import { onMounted } from "vue";
import { ref } from "vue";

const emit = defineEmits(["update:query", "ok"]);
const props = defineProps<{
  keyword: string;
  query: any;
}>();

const queryConfig = ref();
const value = ref();
onMounted(() => {
  queryConfig.value = props.query;
});
const search = () => {
  queryConfig.value[props.keyword] = value.value;
  emit("ok", queryConfig.value);
};
</script>
