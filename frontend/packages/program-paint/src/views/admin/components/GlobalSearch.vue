<template>
  <div class="flex flex-s global-search">
    <div class="flex search-input">
      <input
        v-model="kw"
        :placeholder="placeholder"
        @keydown.enter="search"
        @blur="onBlur"
        @focus="onFocus"
      />
      <!-- <a-button size="large" status="danger" @click="refresh">
          {{ tc["重置"] }}
        </a-button> -->
      <div class="search-button text-white flex flex-s">
        <div class="px-12" @click="search">
          <IconSearch :size="16" />
        </div>
        <div class="px-12" @click="reset">
          <IconDelete :size="16" />
        </div>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
  import { ref } from 'vue';

  const emit = defineEmits([
    'search',
    'update:keyword',
    'reset',
    'onBlur',
    'onFocus',
  ]);

  const kw = ref('');
  const props = defineProps<{
    keyword: string;
    placeholder?: string;
  }>();
  const reset = () => {
    emit('reset');
    kw.value = '';
  };
  const search = () => {
    emit('update:keyword', kw.value);
    emit('search', kw.value);
  };

  const onBlur = () => {
    emit('onBlur');
  };
  const onFocus = () => {
    emit('onFocus');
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
      width: 400px;
      border: 2px solid #111;
      border-radius: 20px;
      color: #333;
      line-height: 36px;
      padding-left: 20px;
      font-size: 14px;
    }

    .search-button {
      position: absolute;
      width: fit-content;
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
      div {
        height: 100%;
        line-height: 40px;
        text-align: center;
        &:hover {
          background-color: rgb(73, 73, 73);
        }
      }
    }
  }
</style>
