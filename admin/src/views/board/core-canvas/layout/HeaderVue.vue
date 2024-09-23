<template>
  <div class="layout-header">
    <div class="flex justify-between items-center px-4">
      <div class="flex flex-1">
        <div class="mr-4 flex gap-x-4 x-button px-4 items-center">
          <a-popover trigger="click" placement="rightTop" :title="t('警告')">
            <a-button type="ghost">
              <HomeOutlined />
            </a-button>
            <template #content>
              {{ t('请保存内容后再退出') }}
              <a-divider class="my-4" />
              <div class="flex gap-x-4">
                <a-button @click="clear">{{ t('确定') }}</a-button>
                <a-button>{{ t('取消') }}</a-button>
              </div>
            </template>
          </a-popover>
        </div>
        <!-- 顶部图形工具栏 -->
      </div>
      <div class="flex items-center gap-x-4">
        <a-button>
          <reload-outlined class="cursor-pointer" :size="20" @click="randomName" />
        </a-button>
        <span>
          <a-input v-model:value="stageConfig.name" type="text" />
        </span>
        <div class="flex items-center gap-x-4">
          <a-button @click="save">{{ t('保存') }}</a-button>
          <a-button type="primary" @click="preview">{{ t('预览') }}</a-button>
        </div>
      </div>
      <div class="flex-1">
        <a-button type="text" @click="exportJson">
          <ExportOutlined></ExportOutlined>
        </a-button>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { nanoid } from 'nanoid';
import { useRouter } from 'vue-router';
import { send } from '../modules/preview/bus';
import { showPreview, tipsModal } from './bus';
import { stageConfig } from '../data/stage';
import { getBoundCount } from '@/api/modules/esl/template';
import Modal from 'ant-design-vue/es/modal/Modal';
import { downloadText } from '../utils/dom.utils';
import { HomeOutlined, type ExportOutlined } from '@ant-design/icons-vue';

const router = useRouter();
const { t } = useI18n();
const clear = () => {
  router.back();
};
const randomName = () => {
  stageConfig.value.name = nanoid().slice(0, 5);
};

/**
 * @description: 下发
 */
const save = async () => {
  send();
  /* 如果ID为空则保存新的模板 */
  if (stageConfig.value.id) {
    const result = await getBoundCount(stageConfig.value.id);
    if (Number(result.data) > 0) {
      tipsModal.value = true;
      Modal.confirm({
        title: '立即下发',
        content: '立即下发',
        onOk() {
          send(true);
        },
      });
    }
  }
};
const preview = () => {
  showPreview.value = true;
};

const exportJson = () => {
  downloadText(JSON.stringify(stageConfig.value), 'CONFIG.json');
};
</script>

<style lang="scss" scoped>
.layout-header {
  line-height: 48px;
  height: 48px;
  border-bottom: 1px solid var(--border-color);
}
</style>
