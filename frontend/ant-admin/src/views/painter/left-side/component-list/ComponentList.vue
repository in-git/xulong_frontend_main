<template>
  <div>
    <!-- static -->
    <a-card :bordered="false" title="Base Component">
      <ul class="component-list">
        <li v-for="item in componentList" :key="item.type" @click="createShape(item.type)">
          <img :src="item.image" width="24" alt="" />
          <div class="text-999 text-12">{{ item.label }}</div>
        </li>
      </ul>
    </a-card>
    <!--  -->
    <a-card class="mt-8" title="Dynamic list">
      <ul class="component-list">
        <li v-for="item in dynamicComponentList" :key="item.type" @click="createShape(item.type)">
          <img :src="item.image" width="24" alt="" />
          <div class="text-999 text-12">{{ item.label }}</div>
        </li>
      </ul>
    </a-card>
    <!--  -->
    <a-card
      class="mt-8"
      title="Dynamic text"
      :body-style="{ maxHeight: '516px', overflow: 'auto' }"
      :loading="loading"
    >
      <template #extra>
        <a-tooltip title="Update local fields">
          <a-button type="link" @click="getFieldList(true)">
            <ReloadOutlined />
          </a-button>
        </a-tooltip>
      </template>
      <ul class="component-list dynamic-list" ref="dynamicRef">
        <li
          v-for="item in painterStore.$state.additionalFields"
          :key="item.fieldId"
          @click="createDynamicText(item.fieldName, item.fieldType)"
        >
          <img :src="textPng" width="24" />
          <div class="text-10 text-999 text-nowrap">
            {{ item.fieldName }}
          </div>
        </li>
      </ul>
    </a-card>
  </div>
</template>

<script setup lang="ts">
import { expandFields } from '@/api/modules/data/field/field';
import { usePainterStore } from '@/store/painter/painter';
import { ReloadOutlined } from '@ant-design/icons-vue';
import { useSortable } from '@vueuse/integrations/useSortable';
import textPng from '../../assets/text.png';
import { componentList, createDynamicText, createShape, dynamicComponentList } from '../data';

const dynamicRef = ref();
const painterStore = usePainterStore();
const loading = ref(false);

const getFieldList = async (update = false) => {
  loading.value = true;
  const { data } = await expandFields(true);
  if (update) {
    painterStore.$state.additionalFields = [];
  }
  if (painterStore.$state.additionalFields.length === 0) {
    painterStore.$state.additionalFields = data.data || [];
  }
  loading.value = false;
};

onMounted(async () => {
  await getFieldList();
  nextTick(() => {
    useSortable(dynamicRef, painterStore.$state.additionalFields, {
      animation: 200,
    });
  });
});
</script>

<style lang="scss" scoped>
.component-list {
  display: grid;
  gap: 8px;
  grid-template-columns: repeat(auto-fit, minmax(48px, 0.33fr));
  li {
    width: 100%;
    text-align: center;
    background: #f7f7f7;
    min-height: 36px;
    padding: 4px 0;
    border-radius: var(--radius);
    cursor: pointer;
    &:hover {
      background: #e5e5e5;
      div {
        color: #333;
      }
    }
  }
}
.dynamic-list {
  grid-template-columns: repeat(auto-fit, minmax(64px, 0.5fr)) !important;
}
</style>
