<template>
  <div class="layout-header">
    <div class="flex justify-between align-center px-4">
      <div class="flex flex-1">
        <div class="mr-4 flex gc-4 x-button px-16 align-center">
          <a-popover trigger="click" position="right" :title="t['警告']">
            <a-button type="outline">
              <IconHome />
            </a-button>
            <template #content>
              {{ t["请保存内容后再退出"] }}
              <a-divider margin="8px" />
              <div class="flex gc-4">
                <a-button @click="clear">
                  {{ tc["确定"] }}
                </a-button>
                <a-button>
                  {{ tc["取消"] }}
                </a-button>
              </div>
            </template>
          </a-popover>
        </div>
        <!-- 顶部图形工具栏 -->
      </div>
      <div class="flex align-center gc-4">
        {{ t["模板名称"] }}
        <span>
          <input v-model.trim="stageConfig.name" v-noPaste type="text" />
        </span>
        <div class="flex align-center gc-4">
          <a-button class="random">
            <IconRefresh class="cursor-pointer" :size="20" @click="randomName" />
          </a-button>
          <a-button type="outline" @click="save">
            {{ t["保存"] }}
          </a-button>
          <a-button type="primary" @click="preview">
            {{ t["预览"] }}
          </a-button>
        </div>
      </div>
      <div class="flex-1 flex justify-right">
        <a-button type="text" @click="exportJson">
          <IconExport></IconExport>
        </a-button>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { getBoundCount } from "@/api/service/template/template";
import { stageConfig } from "@/data/bus/stage";
import translate from "@/hook/useTranslate";
import { downloadText } from "@/utils/utils";
import { nanoid } from "nanoid";
import { useRouter } from "vue-router";
import { Modal } from "@arco-design/web-vue";
import { send } from "../modules/preview/bus";
import { showPreview, tipsModal } from "./bus";

const t = translate("模板模块");
const tc = translate("公共模块");
const router = useRouter();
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
        title: t.value["立即下发"],
        content: t.value["立即下发"],
        onOk() {
          send(true);
        },
        okText: "Ok",
        cancelText: "Cancel"
      });
    }
  }
};
const preview = () => {
  showPreview.value = true;
};

const exportJson = () => {
  downloadText(JSON.stringify(stageConfig.value), "CONFIG.json");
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
