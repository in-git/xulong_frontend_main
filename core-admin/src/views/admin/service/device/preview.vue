<template>
  <div class="preview flex flex-s" @wheel.prevent="onWheel">
    <div class="dispatch">
      <a-card hoverable>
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
    <div class="image-container flex flex-s">
      <img :src="image" :style="{ transform: `scale(${scale})` }" />
    </div>
  </div>
</template>

<script setup lang="ts">
import { saveAndSend } from "@/api/service/priceTag/priceTag";
import translate from "@/hook/useTranslate";
import { Message } from "@arco-design/web-vue";
import { computed, ref } from "vue";
import { boundMedia } from "@/api/service/lcd-device/lcd-device";
import { resp } from "@/utils/form";
import { form, stationList } from "../priceTag/data/form";
import { deviceMode, goodsList, showDispatch } from "./form";
import { list } from "../lcd-device/data/curd";

const loading = ref(false);
const t = translate("绑定下发");
const stationId = ref("");

const scale = ref(1);
const image = computed(() => {
  return form.value.imgSrc;
});
const onWheel = (e: WheelEvent) => {
  if (e.deltaY > 0) {
    scale.value += 0.2;
  } else if (scale.value > 0.4) {
    scale.value -= 0.2;
  }
};
/**
 * 注释: 保存下发
 *
 * */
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
        goodsList: goodsList.value
      });
      if (code === 200) {
        Message.success(msg);
      }
    } else {
      await resp(boundMedia, {
        templateId,
        mediaId: tagId,
        goodsList: goodsList.value
      });
      list();
    }
  } catch (error) {
    loading.value = false;
  }
  loading.value = false;
  showDispatch.value = false;
};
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
