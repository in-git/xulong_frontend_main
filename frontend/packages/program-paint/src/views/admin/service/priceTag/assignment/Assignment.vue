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
        <a-tabs>
          <a-tab-pane key="1" title="批量迁移">
            <Migration></Migration>
          </a-tab-pane>
          <a-tab-pane key="2" title="少量迁移"> <Part></Part></a-tab-pane>
          <a-tab-pane key="3" title="整店迁移"> <Overall></Overall></a-tab-pane>
        </a-tabs>
      </section>
    </div>
  </div>
</template>

<script setup lang="ts">
  import { ref } from 'vue';
  import { showAssigment } from '../form';
  import Overall from './Overall.vue';
  import Part from './Part.vue';
  import Migration from './Migration.vue';

  type ITab = {
    title: string;
    id: number;
  };
  const tabs = ref<ITab[]>([
    {
      title: '批量迁移',
      id: 0,
    },
    {
      title: '少量迁移',
      id: 1,
    },
    {
      title: '整店迁移',
      id: 2,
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
