<template>
  <div>
    <a-form
      size="mini"
      :model="form"
      @submit="updateItem"
      :wrapper-col-props="{ span: 16 }"
      :label-col-props="{ span: 8 }"
    >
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
      <a-form-item
        field="retailPrice"
        :rules="{ required: true, message: tc['校验失败'] }"
        :label="t['零售价']"
      >
        <a-input-number
          allow-clear
          :max-length="18"
          v-model="form.retailPrice"
          show-word-limit
        />
      </a-form-item>
      <!--  -->
      <a-form-item
        field="memberPrice"
        :rules="{ required: true, message: tc['校验失败'] }"
        :label="t['会员价']"
      >
        <a-input-number
          allow-clear
          :max-length="18"
          v-model="form.memberPrice"
          show-word-limit
        />
      </a-form-item>
      <!--  -->
      <a-form-item
        field="qrcodeUrl"
        :rules="{ required: true, message: tc['校验失败'] }"
        :label="t['二维码URL']"
      >
        <a-input allow-clear v-model="form.qrcodeUrl" show-word-limit />
      </a-form-item>
      <!--  -->
      <a-form-item
        field="barCode"
        :rules="{ required: true, message: tc['条形码'] }"
        :label="t['条形码']"
      >
        <a-input allow-clear v-model="form.barCode" show-word-limit />
      </a-form-item>
      <!--  -->
      <a-form-item
        field="salePrice"
        :rules="{ required: true, message: tc['校验失败'] }"
        :label="t['促销价']"
      >
        <a-input-number
          allow-clear
          :max-length="18"
          v-model="form.salePrice"
          show-word-limit
        />
      </a-form-item>
      <!--  -->
      <a-form-item
        field="salesUnit"
        :rules="{ required: true, message: tc['校验失败'] }"
        :label="t['计价单位']"
      >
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

const t = translate("商品信息");
const tc = translate("公共模块");

/**
 * todo:
 *
 * */
const updateItem = () => {};
</script>

<style lang="scss" scoped></style>
