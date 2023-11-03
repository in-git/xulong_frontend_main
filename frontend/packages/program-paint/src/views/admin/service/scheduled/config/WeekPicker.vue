<template>
  <div class="weekpick gc-4 w-100">
    <div
      v-for="item in weeks"
      :key="item.value"
      class="week flex flex-s flex-wrap text-999"
      :class="{ active: selectedKeys.has(item.value) }"
      @click="selectItem(item.value)"
    >
      {{ item.lable }}
    </div>
  </div>
</template>

<script setup lang="ts">
  import translate from '@/hook/useTranslate';
  import { onMounted, ref, watch } from 'vue';

  const props = defineProps<{
    modelValue: any[];
  }>();
  const selectedKeys = ref(new Set());
  const emit = defineEmits(['update:modelValue']);
  const t = translate('定时任务');
  watch(
    props,
    () => {
      selectedKeys.value.clear();
      props.modelValue.forEach((item: string) => {
        if (typeof item === 'string') return;
        selectedKeys.value.add(item);
      });
    },
    {
      deep: true,
      immediate: true,
    }
  );
  const selectItem = (week: number) => {
    if (selectedKeys.value.has(week)) {
      selectedKeys.value.delete(week);
    } else {
      selectedKeys.value.add(week);
    }
    emit('update:modelValue', Array.from(selectedKeys.value));
  };
  const weeks = ref([
    {
      lable: t.value['一'],
      value: 2,
    },
    {
      lable: t.value['二'],
      value: 3,
    },
    {
      lable: t.value['三'],
      value: 4,
    },
    {
      lable: t.value['四'],
      value: 5,
    },
    {
      lable: t.value['五'],
      value: 6,
    },
    {
      lable: t.value['六'],
      value: 7,
    },
    {
      lable: t.value['日'],
      value: 1,
    },
  ]);
</script>

<style lang="scss" scoped>
  .weekpick {
    display: flex;
    width: 100%;
    .week {
      width: 50px;
      height: 50px;
      border: 1px solid #aaa;
      border-radius: 4px;
      cursor: pointer;
    }
    .active {
      background-color: $primary;
      color: white;
      border: 1px solid $primary;
    }
  }
</style>
