<template>
  <view>
    <x-container title="快速绑定">
      <div class="gc-2 py-2 px-2 indicate flex align-center">
        <div
          v-for="(item, key) in list"
          class="flex align-center"
          @click="selectItme(key)"
        >
          <div class="mr-2">
            <div class="flex align-center">
              <div class="_button_" :class="{ active: state == key }">
                {{ item.title }}
              </div>
            </div>
          </div>
          <uni-icons type="right" v-if="key !== 2"></uni-icons>
        </div>
      </div>
      <hr />

      <div class="px-2 mt-2">
        <div v-if="state == 0">
          <card
            :title="tagInfo.title"
            :noInfo="tagInfo.noInfo"
            :src="tagInfo.imgSrc"
            :desc="tagInfo.desc"
            @onRescan="onRescan('tagInfo')"
            @onComfirm="onComfirm(1)"
          />
        </div>
        <div v-if="state == 1">
          <card
            :title="goodsInfo.title"
            :noInfo="goodsInfo.noInfo"
            :src="goodsInfo.imgSrc"
            :desc="goodsInfo.desc"
            @onRescan="onRescan('goodsInfo')"
            @onComfirm="onComfirm(2)"
          />
        </div>
        <div v-if="state == 2">
          <card title="选择模板" :noInfo="noInfo" />
        </div>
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
import { ref } from "vue";
var barcodeModel = uni.requireNativePlugin("iData-BarcodePlugin-BarcodeModule");
const modal = uni.requireNativePlugin("modal");
export default {
  data() {
    return {
      state: 0,
      list: [
        {
          title: "扫描价签",
        },
        {
          title: "扫描商品",
        },
        {
          title: "选择模板",
        },
      ],

      tagInfo: {
        title: "",
        desc: "",
        src: "",
        noInfo: true,
      },
      goodsInfo: {
        title: "",
        desc: "",
        src: "",
        noInfo: true,
      },
      tempalteInfo: {
        title: "",
        desc: "",
        src: "",
        noInfo: true,
      },
    };
  },
  onLoad() {
    barcodeModel.initScan((ret) => {});
  },
  mounted() {
    var globalEvent = uni.requireNativePlugin("globalEvent");
    globalEvent.addEventListener("iDataBarcodeEvent", (e) => {
      switch (this.state) {
        /* 价签 */
        case 0:
          getTagInfoByCode({
            tagCode: e.barcode,
          }).then((res) => {
            var data = res.data;
            this.tagInfo.noInfo = false;
            this.tagInfo.title = data.tagCode.slice(
              10,
              data.tagCode.length - 1
            );
            this.tagInfo.imgSrc = data.imgSrc;
            this.tagInfo.desc = data.goodsName || "未绑定";
            this.tagInfo.tagCode = data.tagCode;
          });
          break;

        /* 商品 */
        case 1:
          findGoodsByBarcode({
            barCode: e.barcode,
          }).then((res) => {
            if (!res.data) {
              uni.showToast({
                title: "没有找到商品",
              });
              return;
            }
            var data = res.data;
            this.goodsInfo.noInfo = false;
            this.goodsInfo.imgSrc = data.goodsPhoto;
            this.goodsInfo.title = data.goodsName || "未绑定";
            this.goodsInfo.desc = "会员价：" + data.salePrice + "￥";
          });
          break;
        /* 模板 */
        case 3:
          break;

        default:
          break;
      }
    });
  },
  methods: {
    selectItme(key) {
      this.state = key;
    },
    onRescan(item) {
      this[item]={
        title: "",
        desc: "",
        src: "",
        noInfo:true
      }
    },
    onComfirm(state) {
      this.state = state;
      this.noInfo = true;
    },
  },
  components: {
    card,
  },
};
</script>

<style lang="scss">
._button_ {
  width: 80px;
  text-align: center;
  line-height: 32px;
}
.active {
  background-color: #222;
  color: wheat;
  border-radius: 16px;
}
hr {
  background-color: #eee;
}
.indicate {
}
</style>
