<template>
  <div>
    <a-form ref="staticForm" size="medium" :model="form" :wrapper-col-props="{ span: 12 }">
      <!--  -->
      <div>
        <a-form-item field="barCode" required :label="t['条形码']">
          <a-input v-model="form.barCode" allow-clear :max-length="120" />
        </a-form-item>

        <a-form-item
          field="goodsName"
          :label="t['商品名称']"
          :rules="{ required: true, message: t['必填'] }"
        >
          <a-input v-model="form.goodsName" :max-length="100" allow-clear />
        </a-form-item>
        <a-form-item field="salePrice" :label="t['促销价']">
          <a-input-number
            v-model="form.salePrice"
            allow-clear
            :precision="2"
            mode="button"
            :step="0.1"
            :min="0"
          />
        </a-form-item>
        <!--  -->
        <a-form-item field="retailPrice" :label="t['零售价']">
          <a-input-number v-model="form.retailPrice" allow-clear mode="button" :precision="2" />
        </a-form-item>
        <!--  -->
        <a-form-item field="memberPrice" :label="t['会员价']">
          <a-input-number v-model="form.memberPrice" allow-clear :precision="2" mode="button" />
        </a-form-item>
        <a-form-item field="category" :label="t['分类']">
          <a-select v-model="form.category" allow-clear :options="categoryList"> </a-select>
        </a-form-item>
        <a-form-item field="productionDate" :label="t['生产日期']">
          <a-input v-model="form.productionDate" allow-clear />
        </a-form-item>
        <a-form-item field="promotionEnd" :label="t['促销结束']">
          <a-input v-model="form.promotionEnd" allow-clear />
        </a-form-item>
        <a-form-item field="promotionBegin" :label="t['促销开始']">
          <a-input v-model="form.promotionEnd" allow-clear />
        </a-form-item>
        <!--  -->

        <a-form-item field="share" :label="t['是否共享']">
          <a-radio-group v-model="form.share" :options="isList" allow-clear />
        </a-form-item>
        <a-divider />

        <div class="grid">
          <a-form-item
            v-for="item in fields"
            :key="item.key"
            :label-col-props="{ span: 8 }"
            :wrapper-col-props="{ span: 16 }"
            :field="item.key"
            :label="t[item.label]"
            allow-clear
          >
            <a-input v-model="(form as any)[item.key]" allow-clear />
          </a-form-item>
        </div>
      </div>
    </a-form>
  </div>
</template>

<script setup lang="ts">
import translate from "@/hook/useTranslate";
import { ref } from "vue";
import { addGoods, updateGoods } from "@/api/service/goods/goods";
import { isList } from "@/data/system/selection";
import { Message } from "@arco-design/web-vue";
import { useEventBus } from "@vueuse/core";
import { fields } from "./data";
import { form, showGoods } from "../data/form";
import { categoryList } from "../data/table";

const staticForm = ref();

const props = defineProps<{
  getList: any;
}>();

const t = translate("商品信息");

const bus = useEventBus("submit");

const validate = async () => {
  try {
    const result = await staticForm.value.validate();
    let res: any;
    if (!result) {
      if (form.value.goodsId) {
        res = await updateGoods(form.value);
      } else {
        res = await addGoods(form.value);
      }
      if (!res.code) {
        form.value.barCode = "";
        form.value.goodsName = "";
        Message.warning(res.msg);
        return;
      }
      Message.success(res.msg);
      showGoods.value = false;
      props.getList();
    }
  } catch (error) {
    // console.log(error);
  }
};
// .then(async(res) => {
// });
bus.on(() => {
  validate();
});
</script>

<style lang="scss" scoped>
input {
  border: 1px solid #eee;
  line-height: 30px;
}
.grid {
  grid-template-columns: repeat(3, 1fr);
  column-gap: 12px;
}
</style>
