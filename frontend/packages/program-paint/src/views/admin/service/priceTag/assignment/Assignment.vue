<template>
  <div v-if="showAssigment" class="assigment flex-col flex-s">
    <div class="inner w-50 h-70 flex flex-col">
      <div class="head flex justify-between align-center">
        <div>分配</div>
        <div>
          <a-button size="mini" shape="circle" @click="showAssigment = false">
            <IconClose></IconClose>
          </a-button>
        </div>
      </div>

      <section>
        <div class="flex tabs align-center">
          <div
            v-for="(item, key) in tabs"
            :key="key"
            class="tab"
            :class="{ active: currentTab.id === item.id }"
            @click="selectTab(item)"
          >
            {{ item.title }}
          </div>
        </div>
      </section>
      <section class="flex-1">
        <template v-if="currentTab.id === 0">
          <Part></Part>
        </template>
        <template v-else>
          <Overall></Overall>
        </template>
      </section>
    </div>
  </div>
</template>

<script setup lang="ts">
  import { ref } from 'vue';
  import { showAssigment } from '../form';
  import Overall from './Overall.vue';
  import Part from './Part.vue';

  type ITab = {
    title: string;
    id: number;
  };
  const tabs = ref<ITab[]>([
    {
      title: '部分迁移',
      id: 0,
    },
    {
      title: '整店迁移',
      id: 1,
    },
  ]);

  const currentTab = ref({
    ...tabs.value[0],
  });

  const selectTab = (tab: ITab) => {
    currentTab.value = tab;
  };
</script>

<style lang="scss" scoped>
  @import './style.scss';
</style>
