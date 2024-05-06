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
      <a-descriptions-item :label="t['会员价']">
        {{ data.memberPrice }}
      </a-descriptions-item>
      <a-descriptions-item :label="t['促销价']">
        {{ data.salePrice }}
      </a-descriptions-item>
      <a-descriptions-item :label="t['商品图片']">
        <a-image v-if="data.goodsPhoto" :src="data.goodsPhoto" width="200px"> </a-image>
      </a-descriptions-item>
    </a-descriptions>
  </div>
</template>

<script setup lang="ts">
import { Goods } from "@/api/service/goods/types";
import translate from "@/hook/useTranslate";

const t = translate("商品信息");
const props = defineProps<{
  data?: Goods;
}>();
</script>

<style lang="scss" scoped></style>
