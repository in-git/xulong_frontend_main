<template>
  <div class="filed-list px-16">
    <a-scrollbar style="height: 320px; overflow: auto">
      <a-form size="mini" :model="form" >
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
import { listField } from "@/api/service/field/field";
import { ref } from "vue";
import { watch } from "vue";
import { getGoods } from "@/api/service/goods/goods";
const t = translate("商品信息");
const tc = translate("公共模块");

watch(
  form,
  async () => {
    const goodsId = form.value.goodsId;
    if (!goodsId) {
      listField({
        pageSize: 100,
      }).then((res) => {
        form.value.expands = res.rows;
      });
    } else {
      const goodsInfo = await getGoods(goodsId);
      form.value.expands = goodsInfo.data.expands;
    }
  },
  {
    immediate: true,
  }
);
</script>

<style lang="scss" scoped>
.filed-list {
}
</style>
