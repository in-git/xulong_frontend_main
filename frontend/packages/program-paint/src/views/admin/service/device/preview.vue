<template>
  <div class="preview flex flex-s">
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
            {{ t['下发'] }}
          </a-button>
        </div>
      </a-card>
    </div>
    <a-image :src="image" alt="没有图片或者加载失败"> </a-image>
  </div>
</template>

<script setup lang="ts">
import { computed } from "vue";
import { form } from "./form";
import { saveAndSend } from "@/api/service/device/device";
import { ref } from "vue";
import { Message } from "@arco-design/web-vue";
import translate from "@/hook/useTranslate";
const loading = ref(false);
const t = translate("绑定下发");
const image = computed(() => {
  return form.value.imgSrc;
});

/**
 * todo: 保存下发
 *
 * */
const save = () => {
  loading.value = true;
  saveAndSend(form.value).then((res) => {
    if (res.code === 200) {
      loading.value = false;
      Message.success(res.msg);
    }
  });
};
</script>

<style lang="scss" scoped>
.preview {
  min-width: 600px;
  background-color: #eee;
  position: relative;
  .dispatch {
    position: absolute;
    top: 0;
    left: 0;
    width: 100%;
  }
}
</style>
