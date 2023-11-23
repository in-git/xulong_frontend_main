<template>
  <div class="layout-header">
    <div class="flex justify-between align-center px-4">
      <div class="flex flex-1">
        <div class="mr-4 flex gc-4 x-button px-16 align-center">
          <a-popover
            v-model:popup-visible="modal"
            trigger="click"
            position="right"
            :title="t['警告']"
          >
            <a-button shape="circle" size="mini" type="secondary">
              <IconHome />
            </a-button>
            <template #content>
              {{ t['请保存内容后再退出'] }}
              <a-divider margin="8px" />
              <div class="flex gc-4">
                <a-button size="mini" status="danger" @click="clear">
                  {{ tc['确定'] }}
                </a-button>
                <a-button size="mini" status="success" @click="modal = false">
                  {{ tc['取消'] }}
                </a-button>
              </div>
            </template>
          </a-popover>
        </div>

        <!-- 顶部图形工具栏 -->
      </div>
      <div class="flex align-center gc-4">
        {{ t['模板名称'] }}
        <span>
          <input v-model.trim="stageConfig.name" v-noPaste type="text" />
        </span>
        <div class="flex align-center gc-4">
          <a-button size="mini" class="random">
            <IconRefresh
              class="cursor-pointer"
              :size="20"
              @click="randomName"
            />
          </a-button>
          <a-button size="mini" type="outline" @click="save">
            {{ t['保存'] }}
          </a-button>
          <a-button size="mini" type="primary" @click="preview">
            {{ t['预览'] }}
          </a-button>
        </div>
      </div>
      <div class="flex-1 flex justify-right">
        <!-- 个人中心 -->
        <!-- <div class="pr-4 relative">
          <div class="flex flex-s cursor-pointer" @click="displayUserInfo">
            <a-avatar :size="32">
              <IconUser />
            </a-avatar>
          </div>
          <UserInfo v-model:show="showUserInfo" />
        </div> -->
        <a-button size="mini" shape="circle" @click="exportJson">
          <IconExport></IconExport>
        </a-button>
      </div>
    </div>
  </div>

  <a-modal
    v-model:visible="tipsModal"
    :ok-text="t['确定']"
    :cancel-text="t['取消']"
    :title="t['立即下发']"
    width="300px"
    :closable="false"
    @ok="send"
  >
    {{ t['立即下发'] }}
  </a-modal>
</template>

<script setup lang="ts">
  import { stageConfig } from '@/data/bus/stage';
  import { nanoid } from 'nanoid';
  import { useRouter } from 'vue-router';
  import { shapeList } from '@/data/bus/shapes';
  import translate from '@/hook/useTranslate';
  import { ref } from 'vue';
  import { getBoundCount } from '@/api/service/template/template';
  import { downloadText } from '@/utils/utils';
  import { saveTemplate, send } from '../modules/preview/bus';
  import { showPreview, tipsModal } from './bus';

  const modal = ref(false);
  const t = translate('模板模块');
  const tc = translate('公共模块');
  const router = useRouter();
  const clear = () => {
    shapeList.value = [];
    router.back();
  };
  const exportJson = () => {
    downloadText(JSON.stringify(shapeList.value), 'json.json');
  };
  const randomName = () => {
    stageConfig.value.id = '';
    stageConfig.value.name = nanoid().slice(0, 5);
  };

  const save = async () => {
    /* 如果ID为空则保存新的模板 */
    if (stageConfig.value.id) {
      const result = await getBoundCount(stageConfig.value.id);
      if (parseInt(result.data, 10) > 0) {
        tipsModal.value = true;
      }
    }
    saveTemplate();
  };
  const preview = () => {
    showPreview.value = true;
  };
</script>

<style lang="scss" scoped>
  .layout-header {
    line-height: 48px;
    height: 48px;
    background-color: #333;
    color: white;

    .user {
      width: 28px;
      height: 28px;
      border-radius: 50%;
      padding: 2px;
      border: 1px solid #eee;
      img {
        border-radius: 50%;
        width: 100%;
        height: 100%;
      }
    }

    input {
      color: white;
      text-align: center;
      font-size: 14px;
      font-weight: bold;
      line-height: 24px;
      border-radius: $radius-small;
      background-color: #999;
    }
  }
  .random {
    background-color: transparent;
    &:hover {
      background-color: #eeeeee38;
      color: white;
    }
  }
</style>
