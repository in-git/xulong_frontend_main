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
                <span class="text-gray">{{ deviceConfig.details.rssi }}</span>
              </div>
            </li>
          </ul>
        </div>
      </div>
      <br />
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
});
/**
 * 描述:扫描价签
 *
 */
const scanDevice = () => {
  deviceConfig.value.show = true;
  var tagInfo = {
    tagCode: "1024",
  };
  getTagInfoByCode(tagInfo).then((res) => {
    deviceConfig.value.details = res.data;
    console.log(res.data);
    // deviceConfig.value.details.imgSrc = res.data.imgSrc;
  });
};

/**
 * 描述:扫描商品
 *
 */
const scanGoods = () => {
  console.log("扫描商品");
  let params = {
    barCode:2020
  }
  findGoodsByBarcode(2020).then((res) => {
    console.log("res", res);
  });
};
</script>

<style lang="scss" scoped>
.button {
  border: 1px solid #eee;
  background-color: white;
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
}
</style>
