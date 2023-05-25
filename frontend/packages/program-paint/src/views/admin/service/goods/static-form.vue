<template>
  <div>
    <a-form size="mini" :model="form" @submit="updateItem" auto-label-width>
      <a-form-item
        field="goodsName"
        :rules="{ required: true, message: tc['校验失败'] }"
        :label="t['商品名称']"
      >
        <a-input
          allow-clear
          :max-length="18"
          v-model="form.goodsName"
          show-word-limit
        />
      </a-form-item>
      <!--  -->
      <a-form-item field="retailPrice" :label="t['零售价']">
        <a-input-number
          allow-clear
          :max-length="18"
          v-model="form.retailPrice"
          show-word-limit
        />
      </a-form-item>
      <!--  -->
      <a-form-item field="memberPrice" :label="t['会员价']">
        <a-input-number
          allow-clear
          :max-length="18"
          v-model="form.memberPrice"
          show-word-limit
        />
      </a-form-item>
      <!--  -->
      <a-form-item field="salePrice" :label="t['促销价']">
        <a-input-number
          allow-clear
          :max-length="18"
          v-model="form.salePrice"
          show-word-limit
        />
      </a-form-item>
      <!--  -->
      <a-form-item field="qrcodeUrl" :label="t['二维码']">
        <a-input allow-clear v-model="form.qrcodeUrl" show-word-limit />
      </a-form-item>
      <!--  -->
      <a-form-item field="barCode" :label="t['条形码']">
        <a-input allow-clear v-model="form.barCode" show-word-limit />
      </a-form-item>
      <!--  -->
      <a-form-item field="salesUnit" :label="t['计价单位']">
        <a-input
          allow-clear
          :max-length="18"
          v-model="form.salesUnit"
          show-word-limit
        />
      </a-form-item>
    </a-form>
  </div>
</template>

<script setup lang="ts">
import translate from "@/hook/useTranslate";
import { form } from "./form";
import { ref } from "vue";

const t = translate("商品信息");
const tc = translate("公共模块");

const goodsName = ref({
  message: "",
});
const updateItem = () => {};
</script>

<style lang="scss" scoped></style>
