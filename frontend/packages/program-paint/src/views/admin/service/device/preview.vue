<template>
  <div class="preview flex flex-s" @wheel.prevent="onWheel">
    <div class="dispatch">
      <a-card hoverable>
        <div class="flex justify-between">
          <span>{{ t['预览'] }}</span>
          <div class="flex">
            <a-select
              v-model="stationId"
              size="mini"
              :options="stationList"
              style="width: 160px"
              placeholder="请选择基站"
            ></a-select>
            <a-button
              :loading="loading"
              size="small"
              type="primary"
              @click="save"
            >
              {{ t['下发'] }}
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
  import { computed, ref } from 'vue';
  import { saveAndSend } from '@/api/service/device/device';
  import { Message } from '@arco-design/web-vue';
  import translate from '@/hook/useTranslate';
  import { form } from './form';
  import { stationList } from '../priceTag/form';

  const loading = ref(false);
  const t = translate('绑定下发');
  const stationId = ref('');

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
  const save = () => {
    loading.value = true;

    const { tagId, templateId, goodsId } = form.value;
    try {
      saveAndSend({
        tagId,
        templateId,
        goodsId,
        stationId: stationId.value,
      }).then((res) => {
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
