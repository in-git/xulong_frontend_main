<template>
  <view>
    <x-container title="快速绑定">
      <div class="indicate">
        <div class="flex align-center">
          <div class="_button_">绑定价签</div>
          <uni-icons type="right"></uni-icons>
        </div>
      </div>
      <div class="px-2 mt-2">
        <card title="标题" />
      </div>
    </x-container>
  </view>
</template>

<script>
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
import card from "./card.vue";
// var barcodeModel = uni.requireNativePlugin("iData-BarcodePlugin-BarcodeModule");
// const modal = uni.requireNativePlugin("modal");

export default {
  data() {
    return {};
  },
  onLoad() {
    // barcodeModel.initScan((ret) => {});
  },
  mounted() {
    // var globalEvent = uni.requireNativePlugin("globalEvent");
    // globalEvent.addEventListener("iDataBarcodeEvent", (e) => {
    //   console.log(e.barcode);
    // });
  },
  methods: {},
  components: {
    card,
  },
};
</script>

<style lang="scss">
._button_ {
  width: 80px;
  text-align: center;
  line-height: 36px;
}
</style>
