<template>
  <div class="preview flex flex-s" @wheel.prevent="onWheel">
    <div class="dispatch">
      <a-card hoverable>
        <div class="flex justify-between">
          <span>{{ t["预览"] }}</span>
          <a-button
            :loading="loading"
            size="small"
            type="primary"
            @click="save"
          >
            {{ t["下发"] }}
          </a-button>
        </div>
      </a-card>
    </div>
    <img :src="image" :style="{ transform: `scale(${scale})` }" />
  </div>
</template>

<script setup lang="ts">
import { computed } from "vue";
import { form } from "./form";
import { saveAndSend } from "@/api/service/device/device";
import { ref } from "vue";
import { Message } from "@arco-design/web-vue";
import translate from "@/hook/useTranslate";
import { getBoundCount } from '@/api/service/template/template';
const loading = ref(false);
const t = translate("绑定下发");

const scale = ref(1);
const image = computed(() => {
  return form.value.imgSrc;
});
const onWheel = (e: WheelEvent) => {

  if (e.deltaY > 0) {
    scale.value += 0.2;
  } else {
    if (scale.value > 0.4) {
      scale.value -= 0.2;
    }
  }
};

/**
 * 注释: 保存下发
 *
 * */
const save = () => {
  loading.value = true;
  try {
    saveAndSend(form.value).then((res) => {
      if (res.code === 200) {
        Message.success(res.msg);
      }
      loading.value = false;
    });
  } catch (error) {
    loading.value = false;
  }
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
}
</style>
