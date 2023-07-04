<template>
  <div class="flex flex-s">
    <div class="flex search-input">
      <input
        v-model="keyword"
        v-focus
        :placeholder="placeholder"
        @keydown.enter="search"
      />
      <!-- <a-button size="large" status="danger" @click="refresh">
          {{ tc["重置"] }}
        </a-button> -->
      <div class="search-button text-white flex flex-s" @click="search">
        <IconSearch :size="16" />
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { onMounted, watch } from "vue";
import { ref } from "vue";

const emit = defineEmits(["search", "update:keyword"]);

const keyword = ref();
const props = defineProps<{
  keyword: any;
  placeholder: string;
}>();

const search = () => {
  emit("update:keyword", keyword.value);
  emit("search", keyword.value);
};
</script>

<style scoped lang="scss">
.search-input {
  position: relative;
  border-radius: 20px;
  overflow: hidden;
  &:hover {
    .search-button {
      opacity: 1;
    }
  }
  input {
    width: 300px;
    border: 2px solid #111;
    border-radius: 20px;
    text-align: center;
    color: #333;
    line-height: 36px;
  }

  .search-button {
    position: absolute;
    width: 42px;
    height: 100%;
    background-color: #111;
    right: 0;
    cursor: pointer;
    opacity: 0;
    &:hover {
      background-color: #333;
    }
    &:active {
      background-color: #666;
    }
  }
}
</style>
