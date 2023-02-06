<template>
  <div>
    <x-container title="快速绑定">
      <div class="dispacth box flex flex-s">
        <div
          class="button px-2 py-1"
          @click="scanDevice"
          v-if="!deviceConfig.show"
        >
          扫描价签
        </div>
        <div
          class="device w-100 h-100"
          :style="{ background: `url(${deviceConfig.details.imgSrc})` }"
          v-else
        >
          <div class="device-info p-3 h-100 text-white">
            <div>设备信息</div>
          </div>
        </div>
      </div>
      <br>
      <div class="dispacth box flex flex-s">
        <div class="button px-2 py-1" @click="scanGoods">扫描商品</div>
        <div class="device" v-if="goodsConfig.show">扫描的结果</div>
      </div>
      <div class="flex flex-col gr-2">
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
import { ref } from "vue";
const deviceConfig = ref({
  show: false,
  details: {
    src: "",
    goodsName: "",
  },
});
const templateConfig = ref({
  current: "",
  templateOptions: [],
});

var tagInfo = {
  tagCode: "1024",
};
getTagInfoByCode(tagInfo).then((res) => {
  console.log(res);
  deviceConfig.value.details = res.data;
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
});
const scanDevice = () => {
  deviceConfig.value.show = true;
  console.log("扫描设备");
};
const scanGoods = () => {
  console.log("扫描商品");
};
</script>

<style lang="scss" scoped>
.button {
  border: 1px solid #eee;
  background-color: white;
}
.box {
  height: 200px;
  width: 100%;
}
.dispacth {
  border: 1px solid #eee;
  margin-top: 8px;
}
select {
  width: 200px;
  line-height: 24px;
  height: 24px;
}
.device {
  background-position: center;
  background-size: cover !important;
  background-repeat: no-repeat;
  .device-info {
    background-color: #80808057;
  }
}
*{
  box-sizing: border-box;
}
</style>
