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
        <div class="grid-list" v-if="fakeDropdownList.length > 0">
          <template v-for="item in fakeDropdownList">
            <div class="title">
              <a-input disabled allowClear class="w-full" v-model:value="item.origin"></a-input>
            </div>
            <div class="title">
              <a-select
                allowClear
                :options="computedOriginList"
                class="w-full"
                v-model:value="item.target"
              ></a-select>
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
import { fakeDropdownList } from '@/data/fake';
import { DeleteOutlined } from '@ant-design/icons-vue';
import { useCloned } from '@vueuse/core';
import type { DefaultOptionType } from 'ant-design-vue/es/select';
import { nanoid } from 'nanoid';

const { t } = useI18n();
const step = defineModel<number>('step');

const nextStep = () => {
  step.value!++;
};
const cloneList = useCloned(fakeDropdownList.value).cloned.value;

const prevStep = () => {
  step.value = 1;
};
const del = (id: string) => {
  fakeDropdownList.value = fakeDropdownList.value.filter(v => v.id !== id);
};
const clear = () => {
  fakeDropdownList.value = [];
};

const computedOriginList = computed((): DefaultOptionType[] => {
  return cloneList.map(v => {
    const findTarget = fakeDropdownList.value.find(m => {
      if (v.target === m.target) {
        return true;
      }
      return false;
    })?.target;

    return {
      label: v.target,
      value: v.target,
      disabled: !!findTarget,
    };
  });
});

const addField = () => {
  fakeDropdownList.value.push({
    id: nanoid(),
    origin: nanoid().slice(0, 4),
    target: nanoid().slice(4, 8),
  });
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
