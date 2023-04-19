<template>
  <div class="filed-list px-16">
    <a-scrollbar style="height: 400px; overflow: auto">
      <a-form size="mini" :model="form" @submit="updateItem">
        <a-form-item
          field="goodsName"
          :rules="{ required: true, message: tc['校验失败'] }"
          :label="item.fieldName"
          v-for="item in fieldList"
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
const fieldList = ref([] as Array<any>);

watch(form, async () => {
  console.log(form.value);
  const goodsId = form.value.goodsId;
  if (!goodsId) {
    console.log("处理空值");
    listField({
      pageSize: 100,
    }).then((res) => {
      fieldList.value = res.rows;
    });
  } else {
    const goodsInfo = await getGoods(goodsId);

    const { expands } = goodsInfo.data;

    fieldList.value = expands;
    console.log(expands);
  }
},{
  immediate:true
});
/**
 * todo:
 *
 * */
const updateItem = () => {};
</script>

<style lang="scss" scoped>
.filed-list {
}
</style>
