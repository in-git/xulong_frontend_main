<template>
  <div class="history">
    <a-popover placement="bottom" trigger="click" title="History">
      <Icon>
        <HistoryOutlined></HistoryOutlined>
      </Icon>
      <template #content>
        <template v-if="logs.length > 0">
          <ul class="history-ul">
            <li
              v-for="(item, key) in logs"
              :key="key"
              :class="{ active: key === pointer }"
              @click="selectLog(key)"
              ref="historyRef"
              class="flex justify-between align-center"
            >
              <div>
                <a-tag>{{ key }}</a-tag>
                {{ item.name }}
              </div>
              <div class="text-12 text-999">
                {{ item.time }}
              </div>
            </li>
          </ul>
          <div class="optional flex gc-4 justify-right align-center">
            <Icon @click="undo">
              <UndoOutlined />
            </Icon>
            <Icon @click="unRedo">
              <RedoOutlined />
            </Icon>
            <a-button danger @click="clear">Clear</a-button>
          </div>
        </template>
        <template v-else>
          <a-empty />
        </template>
      </template>
    </a-popover>
  </div>
</template>

<script setup lang="ts">
import Icon from '@/components/icon/Icon.vue';
import { RedoOutlined } from '@ant-design/icons-vue';
import { screenList } from '../../data/components';
import { clear, logs, pointer, recover, unRedo, undo } from '../../data/redo';
const historyRef = ref<null | HTMLElement[]>();
const selectLog = (index: number) => {
  const data = recover(index);
  if (data) {
    console.log(data.data);

    screenList.value = data.data;
  }
};
onMounted(() => {
  nextTick(() => {
    if (historyRef.value) {
      historyRef.value[pointer.value].scrollIntoView();
    }
  });
});
</script>

<style lang="scss" scoped>
.history-ul {
  max-height: 200px;
  overflow-y: auto;
  width: 300px;
  li {
    padding: 8px 12px;
    cursor: pointer;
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
  border-top: 1px solid #eee;
  padding: 8px 0 0 0;
}
</style>
