<template>
  <div>
    <a-modal title="提交详情" v-model:open="visible" width="70%" :footer="false">
      <a-form>
        <a-form-item label="客户端">
          {{ data.clientTypeName }}
        </a-form-item>
        <a-form-item label="用户数">
          {{ data.users.length }}
        </a-form-item>
        <div class="flex gap-4">
          <a-form-item label="关联" class="flex-1">
            <a-table size="small" :data-source="data.refs" :columns="refColumns"></a-table>
          </a-form-item>
          <a-form-item label="EXCEL" class="flex-1">
            <a-card>
              <a-tag v-for="item in data.excelColumn">
                {{ Object.keys(item)[0] }}
              </a-tag>
              <a-empty v-if="data.excelColumn.length === 0" />
            </a-card>
          </a-form-item>
        </div>
        <a-form-item class="sticky bottom-0 right-0">
          <div class="text-right">
            <a-button type="primary" danger @click="stop">
              停止
              <template #icon>
                <StopOutlined />
              </template>
            </a-button>
          </div>
        </a-form-item>
      </a-form>
    </a-modal>
  </div>
</template>

<script setup lang="ts">
import axios from 'axios';
import type { MainForm } from '..';
import { refColumns } from './data';

const visible = defineModel<boolean>('visible');
const props = defineProps<{
  data: MainForm;
}>();

const stop = async () => {
  try {
    const { data } = await axios.get(`/stop/${props.data.clientTypeName}`);
    console.log(data);
    visible.value = false;
  } catch (error) {}
};

const onbeforeunload_handler = () => {
  var warning = '确认退出?';
  confirm('确定退出吗');
  return warning;
};

window.onbeforeunload = onbeforeunload_handler;
</script>

<style lang="scss" scoped></style>
