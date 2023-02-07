<template>
  <div>
    <x-container title="快速绑定">
      <div class="dispacth box flex flex-s">
        <!-- 扫描价签 -->
        <div
          class="button px-2 py-1"
          @click="scanDevice"
          v-if="!deviceConfig.show"
        >
          扫描价签
        </div>

        <!-- 扫描的结果 -->
        <div class="device w-100 h-100" v-else>
          <div class="image" v-if="!!deviceConfig.details.imgSrc">
            <img :src="deviceConfig.details.imgSrc" alt="" />
          </div>
          <!-- 商品信息 -->
          <ul class="my-4 info-list">
            <li>价签信息</li>
            <li class="flex justify-between">
              <div>商品名</div>
              <div class="text-gray">{{ deviceConfig.details.goodsName }}</div>
            </li>
            <li class="flex justify-between">
              <div>电量</div>
              <div>
                <span v-if="!deviceConfig.details.power">空</span>
                <span class="text-gray">{{ deviceConfig.details.power }}</span>
              </div>
            </li>
            <li class="flex justify-between">
              <div>信号</div>
              <div>
                <span v-if="!deviceConfig.details.power">空</span>
                <span class="text-gray" v-else>{{
                  deviceConfig.details.rssi
                }}</span>
              </div>
            </li>
          </ul>

          <div class="button-block danger" @click="deviceConfig.show = false">
            重新扫描
          </div>
        </div>
      </div>
      <br />
      <div
        class="dispacth box"
        :class="[!goodsConfig.show ? 'flex flex-s' : '']"
      >
        <div v-if="!goodsConfig.show" class="h-100 text-center">
          <div class="button px-2 py-1 h-100" @click="scanGoods">扫描商品</div>
        </div>
        <div class="device w-100 h-100" v-else>
          <ul class="my-4 info-list">
            <li>商品信息</li>
            <li class="flex justify-between">
              <div>商品名</div>
              <div class="text-gray">{{ goodsConfig.details.goodsName }}</div>
            </li>
            <li class="flex justify-between">
              <div>会员价</div>
              <div class="text-gray">{{ goodsConfig.details.memberPrice }}</div>
            </li>
            <li class="flex justify-between">
              <div>零售价</div>
              <div class="text-gray">{{ goodsConfig.details.retailPrice }}</div>
            </li>
            <li class="flex justify-between">
              <div>促销价</div>
              <div class="text-gray">
                <div v-if="!!goodsConfig.details.salePrice">
                  {{ goodsConfig.details.salePrice }}
                </div>
                <div v-else>空</div>
              </div>
            </li>
          </ul>
        </div>
      </div>
      <div class="flex flex-col gr-2 template">
        <div>选择模板</div>
        <div>
          <select @change="onTemplateChange">
            <option
              v-for="item in templateConfig.templateOptions"
              :value="item.value"
            >
              {{ item.text }}
            </option>
          </select>
        </div>
      </div>

      <div class="button-block primary mt-4" @click="save">下发</div>
    </x-container>
  </div>
</template>

<script setup>
import {
  clickTplPreviewWithGoods,
  findGoodsByBarcode,
  getGoods,
  getPriceTag,
  getTagInfoByCode,
  listTemplate,
  saveAndSend,
  updatePriceTag,
} from "../../http/api";
import { ref, onMounted } from "vue";

const save = () => {
  saveAndSend({
    ...deviceConfig.value.details,
  });
};

/**
 * 描述:初始化
 *
 */
onMounted(() => {
  barcodeModel.initScan((ret) => {});
  globalEvent.addEventListener("iDataBarcodeEvent", function (e) {
    if (mode.value) {
      getTagInfoByCode({
        tagCode: e.barcode,
      }).then((res) => {
        if (!res.data) {
          deviceConfig.value.show = false;
        } else {
          deviceConfig.value.details = res.data;
          deviceConfig.value.show = true;
        }
      });
    } else {
      findGoodsByBarcode({
        barCode: e.barcode,
      }).then((res) => {
        console.log("res", res);
        if (!res.data) {
          uni.showToast({
            title: "没有找到相关信息",
          });
          goodsConfig.value.show = false;
        } else {
          goodsConfig.value.show = true;
          goodsConfig.value.details = res.data;
        }
      });
    }
  });
});
/* 用其他库发起扫描请求，只能在设备上调试 */
var barcodeModel = uni.requireNativePlugin("iData-BarcodePlugin-BarcodeModule");

/* 全局监听结果 */
var globalEvent = uni.requireNativePlugin("globalEvent");
/**
 * 描述：设备的属性
 *
 */
/* 用来区分商品和价签 */
const mode = ref(false);
const deviceConfig = ref({
  show: false,
  details: {
    imgSrc: "",
    goodsName: "",
  },
});
const templateConfig = ref({
  current: "",
  templateOptions: [],
});

const onTemplateChange = () => {
  console.log("模板发生改变");
};
listTemplate().then((res) => {
  var templateList = res.rows;
  templateList.forEach((templateItem) => {
    templateConfig.value.templateOptions.push({
      value: templateItem.templateId,
      text: templateItem.templateName,
    });
  });
});

const goodsConfig = ref({
  show: false,
  details: {},
});
/**
 * 描述:扫描价签
 *
 */
const scanDevice = () => {
  // 这里不用调用
  barcodeModel.scanStart(() => {});
  mode.value = true;
};

/**
 * 描述:扫描商品
 *
 */
const scanGoods = () => {
  barcodeModel.scanStart(() => {});
  mode.value = false;
};
</script>

<style lang="scss" scoped>
.button {
  border: 1px solid #eee;
  background-color: white;
  max-width: 200px;
  display: inline-block;
}
.box {
  width: 100%;
  font-size: 14px;
}
.dispacth {
  border: 1px solid #eee;
  min-height: 200px;

  .device {
    background-position: center;
    background-size: cover !important;
    background-repeat: no-repeat;
    .device-info {
      background-color: #80808057;
    }
    img {
      height: 200px;
      width: 100%;
    }
  }
}
select {
  width: 100%;
  line-height: 32px;
  height: 32px;
}
.text-gray {
  color: gray;
}
* {
  box-sizing: border-box;
}
.info-list {
  li {
    padding: 8px 16px;
    background-color: white;
    & div:last-child {
      color: gray;
    }
  }
}

.button-block {
  width: 100%;
  height: 32px;
  line-height: 32px;
  text-align: center;

  color: white;
}
.primary {
  background-color: #00a3e4;
}
.danger {
  background-color: #ff006e;
}
.template {
  min-height: 120px;
}
</style>
