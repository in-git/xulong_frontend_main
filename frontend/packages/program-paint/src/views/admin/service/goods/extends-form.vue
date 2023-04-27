<template>
  <div class="filed-list px-16">
    <a-scrollbar style="height: 320px; overflow: auto">
      <a-form
        size="mini"
        :model="form"
        :wrapper-col-props="{ span: 16 }"
      :label-col-props="{ span: 8 }"
      >
        <a-form-item
          field="goodsName"
          :rules="{ required: true, message: tc['校验失败'] }"
          :label="item.fieldName"
          v-for="item in form.expands"
        >
          <a-input
            allow-clear
            :max-length="18"
            v-model="item.value"
            show-word-limit
          />
        </a-form-item>
      </a-form>
    </a-scrollbar>
  </div>
</template>

<script setup lang="ts">
import translate from "@/hook/useTranslate";
import { form } from "./form";
const t = translate("商品信息");
const tc = translate("公共模块");
</script>

<style lang="scss" scoped></style>
