<template>
  <div>
    <a-modal :title="t('Detail')" v-model:open="visible" width="70%" :footer="false">
      <a-result status="success" title="Success"></a-result>
      <a-form>
        <a-form-item :label="t('Client')">
          {{ data.clientTypeName }}
        </a-form-item>
        <a-form-item :label="t('Number of users')">
          {{ data.users.length }}
        </a-form-item>
        <div class="flex gap-4">
          <a-form-item :label="t('Relation')" class="flex-1">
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
              {{ t('Stop') }}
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

const { t } = useI18n();
const visible = defineModel<boolean>('visible');
const props = defineProps<{
  data: MainForm;
}>();

const stop = async () => {
  try {
    const { data } = await axios.get(`/stop/${props.data.clientTypeName}`);
    visible.value = false;
  } catch (error) {}
};
</script>

<style lang="scss" scoped></style>
