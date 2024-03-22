<template>
  <div class="history">
    <Icon @on-click="visible = !visible">
      <HistoryOutlined></HistoryOutlined>
      <template #dropdown>
        <div v-if="visible" class="dropdown py-8">
          <div class="flex justify-between align-center mb-8 px-12">
            <h3>History</h3>
            <a-button type="text" @click="visible = false">
              <CloseOutlined />
            </a-button>
          </div>
          <ul class="history-ul" ref="historyRef" v-if="logs.length > 0">
            <li
              v-for="(item, key) in logs"
              :key="key"
              :class="{ active: key === pointer }"
              @click="selectLog(key)"
              class="flex justify-between align-center"
              ref="logRef"
            >
              <div>
                <a-tag>{{ key }}</a-tag>
                <span class="text-12">
                  {{ item.name }}
                </span>
              </div>
              <div class="text-12 text-999">
                {{ item.time }}
              </div>
            </li>
          </ul>
          <a-empty v-else></a-empty>
          <div class="optional flex gc-4 justify-between align-center px-12">
            <div class="text-999 text-12">Total:{{ logs.length }}</div>
            <div class="flex gc-4 align-center">
              <Icon @click="undo">
                <UndoOutlined />
              </Icon>
              <Icon @click="unRedo">
                <RedoOutlined />
              </Icon>
              <a-button danger @click="clear">Clear</a-button>
            </div>
          </div>
        </div>
      </template>
    </Icon>
  </div>
</template>

<script setup lang="ts">
import Icon from '@/components/icon/Icon.vue';
import { RedoOutlined } from '@ant-design/icons-vue';
import { screenList } from '../../data/components';
import { clear, logs, pointer, recover, unRedo, undo } from '../../data/redo';

const historyRef = ref<null | HTMLElement>();

const logRef = ref<HTMLElement[] | null>();
const visible = ref(false);
const selectLog = (index: number) => {
  const data = recover(index);
  if (data) {
    screenList.value = data.data;
  }
};
watch([visible, pointer], () => {
  nextTick(() => {
    // if (historyRef.value) {
    //   historyRef.value.scrollTo({
    //     top: historyRef.value.scrollHeight,
    //   });
    // }
    if (logRef.value) {
      const el = logRef.value[pointer.value];
      el?.scrollIntoView({
        behavior: 'smooth',
      });
    }
  });
});
</script>

<style lang="scss" scoped>
.dropdown {
  position: absolute;
  top: 100%;
  right: 0;
  width: 340px;
  background-color: white;

  border: 1px solid #eee;
  border-radius: var(--radius);
  box-shadow:
    0 6px 16px 0 rgba(0, 0, 0, 0.08),
    0 3px 6px -4px rgba(0, 0, 0, 0.12),
    0 9px 28px 8px rgba(0, 0, 0, 0.05);
}
.history-ul {
  max-height: 200px;
  overflow-y: auto;
  border: 1px solid #eee;
  li {
    padding: 8px 12px;
    cursor: pointer;

    white-space: nowrap;
    &:hover {
      background-color: #f5f2f3;
    }
  }
  li.active {
    background: var(--primary) !important;
    color: white;
    * {
      color: white;
    }
  }
}
.optional {
  padding: 8px 0 0 0;
}
</style>
