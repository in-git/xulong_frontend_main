<template>
  <div class="layout-header">
    <div class="center px-4 justify-between">
      <a-popover trigger="click" position="right" :title="t['警告']">
        <div>
          <a-button shape="circle" type="outline">
            <IconHome />
          </a-button>
        </div>

        <template #content>
          {{ t["请保存内容后再退出"] }}
          <a-divider margin="8px" />
          <div class="flex gap-2">
            <a-button @click="back">
              {{ tc["确定"] }}
            </a-button>
            <a-button>
              {{ tc["取消"] }}
            </a-button>
          </div>
        </template>
      </a-popover>
      <div class="center">
        <div>
          <a-input :placeholder="t['模板名称']" v-model="stageConfig.name" v-noPaste type="text" />
        </div>
        <a-button>
          <IconRefresh class="cursor-pointer" @click="randomName" />
        </a-button>
      </div>
      <!-- 顶部图形工具栏 -->
      <div class="flex items-center gap-2">
        <div class="flex items-center gap-2">
          <a-button type="outline" @click="preview">
            {{ t["预览"] }}
          </a-button>
          <a-button type="primary" @click="save">
            {{ t["保存"] }}
          </a-button>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { getBoundCount } from "@/api/service/template/template";
import { stageConfig } from "@/data/bus/stage";
import { nanoid } from "nanoid";
import { useRouter } from "vue-router";
import { Message, Modal } from "@arco-design/web-vue";
import { saveTemplate, send } from "../modules/preview/bus";
import { showPreview, tipsModal } from "./bus";

const route = useRoute();
const displayGoHome = ref(true);
const t = translate("模板模块");
const tc = translate("公共模块");
const router = useRouter();
const back = () => {
  const { isSub } = route.query;
  if (isSub === "1") {
    window.parent.postMessage(`close`, "*");
  } else {
    router.back();
  }
};
const randomName = () => (stageConfig.value.name = nanoid().slice(0, 5));

/**
 * @description: 下发
 */
onMounted(() => {
  const { isSub } = route.query;
  displayGoHome.value = isSub !== "1";
});
const save = async () => {
  const { isSub } = route.query;
  if (isSub === "1") {
    await saveTemplate();
    window.parent.postMessage(`close`, "*");
  } else {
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
  }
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
    border-radius: 6px;
    background-color: #999;
  }
}
</style>
