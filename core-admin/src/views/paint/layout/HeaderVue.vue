<template>
  <div class="layout-header">
    <div class="flex justify-between items-center px-4">
      <div class="flex">
        <div class="mr-4 flex gap-2 items-center">
          <a-popover trigger="click" position="right" :title="t['警告']">
            <a-button type="outline">
              <IconHome />
            </a-button>
            <template #content>
              {{ t["请保存内容后再退出"] }}
              <a-divider margin="8px" />
              <div class="flex gap-2">
                <a-button @click="clear">
                  {{ t["确定"] }}
                </a-button>
                <a-button>
                  {{ t["取消"] }}
                </a-button>
              </div>
            </template>
          </a-popover>
        </div>
        <!-- 顶部图形工具栏 -->
      </div>
      <div class="flex items-center gap-2">
        {{ t["模板名称"] }}
        <span>
          <input v-model.trim="stageConfig.name" v-noPaste type="text" />
        </span>
        <div class="flex items-center gap-2">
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
      <div class="flex justify-end items-center">
        <a-button type="text" @click="exportJson">
          <IconExport></IconExport>
        </a-button>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { getBoundCount } from "@/api/service/template/template";
import { stageConfig } from "@/views/paint/modules/data/stage";

import { downloadConfig } from "@/utils/file";
import { Modal } from "@arco-design/web-vue";
import { nanoid } from "nanoid";
import { useRouter } from "vue-router";
import { send } from "../modules/preview/bus";
import { showPreview, tipsModal } from "./bus";

const t = translate("公共模块");
const router = useRouter();
const route = useRoute();
const clear = () => {
  const { lcd } = route.query;
  const name = lcd === "1" ? "Theme-component" : "template";
  router.push({
    name
  });
};
const randomName = () => {
  stageConfig.value.name = nanoid().slice(0, 5);
};

/**
 * @description: 下发
 */
const save = async () => {
  const query = route.query;
  const id = query.id as any;
  stageConfig.value.id = id;
  const templateId = await send(false, id as any);
  if (templateId) {
    router.push({
      query: {
        lcd: stageConfig.value.lcd ? "1" : "",
        id: templateId
      },
      replace: true
    });
  }

  /* 如果ID为空则保存新的模板 */
  if (stageConfig.value.id) {
    const result = await getBoundCount(stageConfig.value.id);
    if (Number(result.data) > 0) {
      tipsModal.value = true;
      Modal.confirm({
        title: t.value?.["立即下发"],
        content: t.value?.["立即下发"],
        onOk() {
          send(true, `${id}`);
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

const exportJson = async () => {
  const { id } = route.query;
  if (!id) {
    await save();
  }
  downloadConfig(`${id}`, stageConfig.value.lcd);
};
</script>

<style lang="scss" scoped>
.layout-header {
  line-height: 48px;
  height: 48px;
  background-color: #333;
  color: white;

  input {
    color: white;
    text-align: center;
    font-size: 14px;
    font-weight: bold;
    line-height: 24px;
    border-radius: 6px;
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
