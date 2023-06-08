<template>
  <div>
    <a-form size="mini" :model="form" auto-label-width ref="staticForm">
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
      <a-form-item field="goodsPhoto" :label="t['商品图片']">
        <div>
          <div v-if="form.goodsPhoto" class="cursor-pointer">
            <a-image
              height="100"
              :src="form.goodsPhoto"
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
import { form, staticForm, fileList } from "./form";
import { ref } from "vue";
import { getToken } from "@/store/modules/user/utils";
import { updateFile } from "@/api/service/utils";
import { useUploadFile } from "@/utils/file";

const uploadConfig = ref({
  host: "/v2/sys/api/upload",
  headers: {
    Authorization: "Bearer " + getToken(),
  },
});

const t = translate("商品信息");
const tc = translate("公共模块");
/**
 * todo:
 *
 * */
const uploadImage = async () => {
  const file = await useUploadFile("image/*");
  const result = await updateFile(file, uploadConfig.value.host);
  form.value.goodsPhoto = result.data.data;
};

/**
 * todo: 更新文件
 *
 * */
const removeFile = () => {
  console.log("update");
  form.value.goodsPhoto = "";
};
</script>

<style lang="scss" scoped></style>
