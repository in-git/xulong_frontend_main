<template>
  <div>
    <div class="fields">
      <div class="center gap-4">
        <a-button type="primary" @click="addField">{{ t('Add field') }}</a-button>
        <a-button @click="clear">{{ t('Clear all') }}</a-button>
      </div>
      <div class="grid grid-cols-3 mt-16">
        <div class="title">{{ t('Customer field') }}</div>
        <div class="title">{{ t('My field') }}</div>
        <div class="title"></div>
      </div>
      <!--  -->
      <div class="mb-8">
        <div class="grid-list" v-if="fieldsList.length > 0">
          <template v-for="item in fieldsList">
            <div class="title">
              <a-select allowClear class="w-full" v-model:value="item.origin"></a-select>
            </div>
            <div class="title">
              <a-select allowClear class="w-full" v-model:value="item.target"></a-select>
            </div>
            <div class="title">
              <a-button @click="del(item.id)">
                <DeleteOutlined />
              </a-button>
            </div>
          </template>
        </div>
        <div v-else class="w-full">
          <a-empty />
        </div>
      </div>
    </div>
    <a-divider></a-divider>
    <div class="center">
      <a-button-group>
        <a-button @click="prevStep">{{ t('Previous step') }}</a-button>
        <a-button @click="nextStep">{{ t('Next step') }}</a-button>
      </a-button-group>
    </div>
  </div>
</template>

<script setup lang="ts">
import { DeleteOutlined } from '@ant-design/icons-vue';
import { nanoid } from 'nanoid';
import type { Fields } from '../types';

const { t } = useI18n();
const step = defineModel<number>('step');

const fieldsList = ref<Fields[]>([]);

const nextStep = () => {
  step.value!++;
};

const addField = () => {
  fieldsList.value.push({
    id: nanoid(),
    origin: nanoid().slice(0, 4),
    target: nanoid().slice(4, 8),
  });
};
const prevStep = () => {
  step.value = 1;
};
const del = (id: string) => {
  fieldsList.value = fieldsList.value.filter(v => v.id !== id);
};
const clear = () => {
  fieldsList.value = [];
};
</script>

<style lang="scss" scoped>
.fields {
  @apply w-[70%] mx-auto;
}
.grid-list {
  max-height: 60vh;
  @apply grid grid-cols-3 overflow-auto mt-4 gap-4 mb-4;
}
.title {
  @apply w-full text-center text-16px;
}
</style>
