<template>
  <div
    class="preview flex-1 min-h-[800px] flex justify-center items-center"
    @wheel.prevent="onWheel"
  >
    <div class="dispatch">
      <a-card>
        <div class="flex justify-between">
          <span>{{ t["预览"] }}</span>
          <div class="flex">
            <a-select
              v-model="stationId"
              :options="stationList"
              style="width: 160px"
              :placeholder="t['请选择基站']"
            ></a-select>
            <a-button :loading="loading" type="primary" @click="save">
              {{ t["下发"] }}
            </a-button>
          </div>
        </div>
      </a-card>
    </div>
    <div class="image-container flex justify-center items-center">
      <img :src="dispatchParams.image" :style="{ transform: `scale(${scale})` }" />
    </div>
  </div>
</template>

<script setup lang="ts">
import { preview, saveAndSend } from "@/api/service/priceTag/priceTag";

import { Message } from "@arco-design/web-vue";

import { boundMedia } from "@/api/service/lcd-device/lcd-device";
import { form, stationList } from "../priceTag/data/form";
import { deviceMode, dispatchParams, showDispatch } from "./form";
import { list } from "../lcd-device/data/curd";

const loading = ref(false);
const t = translate("绑定下发");
const stationId = ref("");

const scale = ref(1);

const onWheel = (e: WheelEvent) => {
  if (e.deltaY > 0) {
    scale.value += 0.2;
  } else if (scale.value > 0.4) {
    scale.value -= 0.2;
  }
};

const save = async () => {
  loading.value = true;
  const { tagId, templateId, goodsId } = form.value;

  try {
    if (deviceMode.value === "ink") {
      const { code, msg } = await saveAndSend({
        tagId,
        templateId,
        goodsId,
        stationId: stationId.value,
        goodsList: dispatchParams.value.goodsList
      });
      if (code === 200) {
        Message.success(msg);
      }
    } else {
      await boundMedia({
        templateId,
        mediaId: tagId,
        goodsList: dispatchParams.value.goodsList
      });
      list();
    }
  } catch (error) {
    loading.value = false;
  }
  loading.value = false;
  showDispatch.value = false;
};
const previewImage = async () => {
  const { data } = await preview({
    goodsList: dispatchParams.value.goodsList,
    templateId: form.value.templateId,
    tagCode: form.value.tagCode
  });
  dispatchParams.value.image = data;
};
watch(
  [() => dispatchParams.value.templateId, () => dispatchParams.value.selectedGoods],
  () => {
    if (dispatchParams.value.templateId && dispatchParams.value.selectedGoods.length > 0) {
      previewImage();
    }
  },
  {
    deep: true,
    immediate: true
  }
);
</script>

<style lang="scss" scoped>
.preview {
  min-width: 400px;
  background-color: #eee;
  position: relative;
  overflow: hidden;

  .dispatch {
    position: absolute;
    top: 0;
    left: 0;
    width: 100%;
  }

  .image-container {
    height: calc(100% - 100px);
    overflow: hidden;
    padding: 20px;
    width: 100%;

    img {
      max-width: 100%;
      transform-origin: 50% 30%;
    }
  }
}
</style>
../priceTag/data/form
