<template>
  <div>
    <a-form ref="staticForm" size="medium" :model="form" layout="vertical">
      <div class="upload flex flex-s">
        <div>
          <a-form-item field="goodsPhoto">
            <div
              v-if="form.goodsPhoto"
              class="cursor-pointer flex flex-col gr-12"
            >
              <a-image
                v-if="!!form.goodsPhoto"
                height="100"
                :src="form.goodsPhoto"
                :preview="false"
                @click="uploadImage"
              ></a-image>
              <div class="text-center">
                <a-button
                  status="danger"
                  shape="circle"
                  @click="form.goodsPhoto = ''"
                >
                  <icon-close />
                </a-button>
              </div>
            </div>
            <div v-else class="text-center">
              <a-button type="primary" @click="uploadImage">
                {{ t['点击上传'] }}
                <icon-upload />
              </a-button>
              <div class="text-999 mt-12">{{ t['商品图片'] }}</div>
            </div>
          </a-form-item>
        </div>
      </div>
      <!--  -->
      <div class="grid">
        <a-form-item
          field="barCode"
          required
          :rules="barcodeRules"
          :label="t['条形码']"
        >
          <a-input v-model="form.barCode" allow-clear :max-length="120" />
          <!-- <input type="number" v-model="form.barCode" class="w-100" /> -->
        </a-form-item>

        <a-form-item
          field="goodsName"
          :label="t['商品名称']"
          :rules="{ required: true, message: t['必填'] }"
        >
          <a-input
            v-model="form.goodsName"
            :max-length="100"
            allow-clear
            show-word-limit
          />
        </a-form-item>

        <!--  -->
        <a-form-item field="retailPrice" :label="t['零售价']">
          <a-input-number
            v-model="form.retailPrice"
            allow-clear
            mode="button"
            :max-length="8"
            show-word-limit
            :precision="2"
            :step="0.1"
            :min="0"
          />
        </a-form-item>
        <!--  -->
        <a-form-item field="memberPrice" :label="t['会员价']">
          <a-input-number
            v-model="form.memberPrice"
            allow-clear
            :max-length="8"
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
            v-model="form.salePrice"
            allow-clear
            :max-length="8"
            show-word-limit
            :precision="2"
            mode="button"
            :step="0.1"
            :min="0"
          />
        </a-form-item>
        <!--  -->
        <a-form-item field="qrcodeUrl" :label="t['二维码']">
          <a-input v-model="form.qrcodeUrl" allow-clear show-word-limit />
        </a-form-item>

        <!--  -->
        <a-form-item field="salesUnit" :label="t['计价单位']">
          <a-input
            v-model="form.salesUnit"
            allow-clear
            :max-length="10"
            show-word-limit
          />
        </a-form-item>
        <a-form-item field="department" :label="t['部门']">
          <a-input v-model="form.department" allow-clear show-word-limit />
        </a-form-item>
        <a-form-item field="category" :label="t['分类']">
          <a-select v-model="form.category" :options="categorys"> </a-select>
        </a-form-item>
        <a-form-item field="shelfLife" :label="t['保质期']">
          <a-input v-model="form.shelfLife" allow-clear show-word-limit />
        </a-form-item>
        <a-form-item field="specif" :label="t['规格']">
          <a-input v-model="form.specif" allow-clear show-word-limit />
        </a-form-item>
        <a-form-item field="sku" :label="t['商品SKU']">
          <a-input v-model="form.sku" allow-clear show-word-limit />
        </a-form-item>
        <a-form-item field="itemNo" :label="t['货号']">
          <a-input v-model="form.itemNo" allow-clear show-word-limit />
        </a-form-item>
        <a-form-item field="stock" :label="t['库存']">
          <a-input-number v-model="form.stock" allow-clear show-word-limit />
        </a-form-item>
        <a-form-item field="grade" :label="t['等级']">
          <a-input v-model="form.grade" allow-clear show-word-limit />
        </a-form-item>
        <a-form-item field="mode" :label="t['模式']">
          <a-input v-model="form.mode" allow-clear show-word-limit />
        </a-form-item>
        <a-form-item field="mode" :label="t['型号']">
          <a-input v-model="form.model" allow-clear show-word-limit />
        </a-form-item>
        <a-form-item field="promotionBegin" :label="t['促销开始']">
          <a-input v-model="form.promotionBegin" allow-clear show-word-limit />
        </a-form-item>
        <a-form-item field="promotionEnd" :label="t['促销结束']">
          <a-input v-model="form.promotionEnd" allow-clear show-word-limit />
        </a-form-item>
        <a-form-item field="productionDate" :label="t['生产日期']">
          <a-input v-model="form.productionDate" allow-clear show-word-limit />
        </a-form-item>
        <a-form-item field="freightSpace" :label="t['仓位']">
          <a-input v-model="form.freightSpace" allow-clear show-word-limit />
        </a-form-item>
        <a-form-item field="origin" :label="t['产地']">
          <a-input v-model="form.origin" allow-clear show-word-limit />
        </a-form-item>
        <a-form-item field="warehouse" :label="t['仓库']">
          <a-input v-model="form.warehouse" allow-clear show-word-limit />
        </a-form-item>
        <a-form-item field="share" :label="t['是否共享']">
          <a-select
            v-model="form.share"
            allow-clear
            show-word-limit
            :options="isList"
          />
        </a-form-item>
      </div>
    </a-form>
  </div>
</template>

<script setup lang="ts">
  import translate from '@/hook/useTranslate';
  import { ref, watch } from 'vue';
  import { getToken } from '@/store/modules/user/utils';
  import { updateFile } from '@/api/service/utils';
  import { useUploadFile } from '@/utils/file';

  import { useEventBus } from '@vueuse/core';
  import { addGoods, listGoods, updateGoods } from '@/api/service/goods/goods';
  import { getResult } from '@/utils/form';
  import { queryCategory } from '@/api/service/goods/category';
  import { GoodsCategory } from '@/api/service/goods/types';
  import { FieldRule } from '@arco-design/web-vue/es/form/interface';
  import { isList } from '@/data/system/selection';
  import { categoryList } from '../category/category';
  import { form, showGoods } from '../form';

  const staticForm = ref();

  const categorys = ref();
  const props = defineProps<{
    getList: any;
  }>();

  const t = translate('商品信息');

  const bus = useEventBus('submit');
  const barcodeRules: FieldRule[] = [
    {
      validator: (value: any, cb: any) => {
        return new Promise<void>((resolve) => {
          if (form.value.goodsId) {
            if (!value) {
              cb(t.value['不能为空']);
            }
            resolve();
            return;
          }
          listGoods({ barCode: form.value.barCode }).then(async (res) => {
            if (!value) {
              cb(t.value['不能为空']);
              resolve();
              return;
            }
            if (res.rows.length > 0) {
              cb(t.value['已存在']);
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
  const uploadConfig = ref({
    host: '/v2/sys/api/upload',
    headers: {
      Authorization: `Bearer ${getToken()}`,
    },
  });
  // onMounted(() => {
  //   getCategorys();
  // });

  const uploadImage = async () => {
    const file = await useUploadFile('image/*');
    const result = await updateFile(file, uploadConfig.value.host);
    form.value.goodsPhoto = result.data.data;
  };

  watch(categoryList, () => {
    getCategorys();
  });
</script>

<style lang="scss" scoped>
  @import './style';
</style>
