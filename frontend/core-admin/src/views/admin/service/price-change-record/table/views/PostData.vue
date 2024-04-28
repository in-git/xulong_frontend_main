<template>
  <div>
    <a-descriptions v-if="data" :column="1">
      <a-descriptions-item :label="t['商品名称']">
        {{ data.goodsName }}
      </a-descriptions-item>
      <a-descriptions-item :label="t['计价单位']">
        {{ data.salesUnit }}
      </a-descriptions-item>
      <a-descriptions-item :label="t['二维码']">
        {{ data.qrcodeUrl }}
      </a-descriptions-item>
      <a-descriptions-item :label="t['零售价']">
        {{ data.retailPrice }}
      </a-descriptions-item>
      <a-descriptions-item :label="t['商品图片']">
        <a-image :src="data.goodsPhoto"> </a-image>
      </a-descriptions-item>
    </a-descriptions>
  </div>
</template>

<script setup lang="ts">
import { Goods } from "@/api/service/goods/types";
import translate from "@/hook/useTranslate";
import { watch } from "vue";

const t = translate("商品信息");
const props = defineProps<{
  data?: Goods;
}>();

watch(
  props,
  () => {
    console.log(props.data);
  },
  { deep: true }
);
</script>

<style lang="scss" scoped></style>
