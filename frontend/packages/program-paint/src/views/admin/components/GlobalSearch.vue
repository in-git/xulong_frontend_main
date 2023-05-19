<template>
  <div class="flex">
    <a-input-group>
      <a-select
        :options="options"
        :style="{ width: '140px' }"
        v-model="keyword"
        @change="setKeyword"
      />
      <a-input-search
        @search="search"
        search-button
        v-model="inputValue"
        @keydown.enter="search"
      >
      </a-input-search>
    </a-input-group>
  </div>
</template>

<script setup lang="ts">
import { onMounted } from "vue";
import { ref } from "vue";

const emit = defineEmits(["update:query", "ok"]);
const props = defineProps<{
  /* 传递待搜索的选项 */
  options: any[];
  query: any;
}>();
/**
 * todo: 设置关键字
 *
 * */
const queryConfig = ref();
const setKeyword = () => {

};
const keyword = ref();
const inputValue = ref();
onMounted(() => {
  queryConfig.value = props.query;
  keyword.value = props.query.keyword;
});
const search = () => {
  for (const key in props.options) {
    const _key: any = props.options[key].value;
    queryConfig.value[_key] = "";
  }
  queryConfig.value[keyword.value] = inputValue.value;
  emit("ok", queryConfig.value);
  emit("update:query", queryConfig.value);
};
</script>
