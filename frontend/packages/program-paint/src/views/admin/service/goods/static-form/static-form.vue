<template>
  <div>
    <a-form size="medium" :model="form" ref="staticForm" layout="horizontal">
      <!--  -->
      <a-form-item field="barCode" required :rules="barcodeRules" :label="t['条形码']">
        <a-input allow-clear v-model="form.barCode" :max-length="120" />
        <!-- <input type="number" v-model="form.barCode" class="w-100" /> -->
      </a-form-item>

      <a-form-item
        field="goodsName"
        :label="t['商品名称']"
        :rules="{ required: true, message: t['必填'] }"
      >
        <a-input
          :max-length="100"
          allow-clear
          v-model="form.goodsName"
          show-word-limit
        />
      </a-form-item>

      <!--  -->
      <a-form-item field="retailPrice" :label="t['零售价']">
        <a-input-number
          allow-clear
          mode="button"
          :max-length="8"
          v-model="form.retailPrice"
          show-word-limit
          :precision="2"
          :step="0.1"
          :min="0"
        />
      </a-form-item>
      <!--  -->
      <a-form-item field="memberPrice" :label="t['会员价']">
        <a-input-number
          allow-clear
          :max-length="8"
          v-model="form.memberPrice"
          show-word-limit
          :precision="2"
          mode="button"
          :min="0"
          :step="0.1"
        />
      </a-form-item>
      <!--  -->
      <a-form-item field="salePrice" :label="t['促销价']">
        <a-input-number
          allow-clear
          :max-length="8"
          v-model="form.salePrice"
          show-word-limit
          :precision="2"
          mode="button"
          :step="0.1"
          :min="0"
        />
      </a-form-item>
      <!--  -->
      <a-form-item field="qrcodeUrl" :label="t['二维码']">
        <a-input allow-clear v-model="form.qrcodeUrl" show-word-limit />
      </a-form-item>

      <!--  -->
      <a-form-item field="salesUnit" :label="t['计价单位']">
        <a-input
          allow-clear
          :max-length="10"
          v-model="form.salesUnit"
          show-word-limit
        />
      </a-form-item>
      <a-form-item field="department" :label="t['部门']">
        <a-input allow-clear v-model="form.department" show-word-limit />
      </a-form-item>
      <a-form-item field="category" :label="t['分类']">
        <a-select v-model="form.category" :options="categorys"> </a-select>
      </a-form-item>
      <a-form-item field="goodsPhoto" :label="t['商品图片']">
        <div>
          <div v-if="form.goodsPhoto" class="cursor-pointer">
            <a-image
              height="100"
              :src="form.goodsPhoto"
              v-if="!!form.goodsPhoto"
              @click="uploadImage"
              :preview="false"
            ></a-image>
            <a-button
              status="danger"
              type="text"
              @click="form.goodsPhoto = ''"
              shape="circle"
            >
              <icon-close />
            </a-button>
          </div>
          <div v-else>
            <a-button size="mini" type="primary" @click="uploadImage">
              {{ t["点击上传"] }}
              <icon-upload />
            </a-button>
          </div>
        </div>
      </a-form-item>
    </a-form>
  </div>
</template>

<script setup lang="ts">
import translate from "@/hook/useTranslate";
import { form, categoryData } from "../form";
import { ref, watch } from "vue";
import { getToken } from "@/store/modules/user/utils";
import { updateFile } from "@/api/service/utils";
import { useUploadFile } from "@/utils/file";

import { useEventBus } from "@vueuse/core";
import { addGoods, listGoods, updateGoods } from "@/api/service/goods/goods";
import { getResult } from "@/utils/form";
import { categoryList, categoryOption } from "../category/category";
import { queryCategory } from "@/api/service/goods/category";
import { onMounted } from "vue";
import { GoodsCategory } from "@/api/service/goods/types";
import { FieldRule } from "@arco-design/web-vue/es/form/interface";

const staticForm = ref();

const categorys = ref();
const props = defineProps<{
  getList: any;
}>();

onMounted(() => {
  getCategorys();
});
const bus = useEventBus("submit");
const barcodeRules: FieldRule[] = [
  {
    validator: (value: any, cb: any) => {
      return new Promise<void>((resolve) => {
        if (form.value.goodsId) {
          if (!value) {
            cb(t.value["不能为空"]);
          }
          resolve();
          return;
        }
        listGoods({ barCode: form.value.barCode }).then(async (res) => {
          if (!value) {
            cb(t.value["不能为空"]);
            resolve();
            return;
          }
          if (res.rows.length > 0) {
            cb(t.value["已存在"]);
            resolve();
            return;
          }
          resolve();
        });
      });
    },
    maxLength: 32,
    required: true,
  },
];
const getCategorys = async () => {
  const data = await queryCategory();
  categorys.value = data.data.map((item: GoodsCategory) => {
    return {
      label: item.categoryName,
      value: item.categoryName,
    };
  });
};
const validate = async () => {
  try {
    const result = await staticForm.value.validate();
    if (!result) {
      if (form.value.goodsId) {
        const res = await updateGoods(form.value);
        getResult(res, null, form.value);
      } else {
        const res = await addGoods(form.value);
        getResult(res, null, form.value);
      }
      props.getList();
    }
  } catch (error) {
    console.log(error);
  }
};
// .then(async(res) => {

// });
bus.on(() => {
  validate();
});
const uploadConfig = ref({
  host: "/v2/sys/api/upload",
  headers: {
    Authorization: "Bearer " + getToken(),
  },
});

const t = translate("商品信息");

const uploadImage = async () => {
  const file = await useUploadFile("image/*");
  const result = await updateFile(file, uploadConfig.value.host);
  form.value.goodsPhoto = result.data.data;
};

watch(categoryList, () => {
  getCategorys();
});
</script>

<style lang="scss" scoped>
input {
  border: 1px solid #eee;
  line-height: 30px;
}
</style>
./category ./category/category
