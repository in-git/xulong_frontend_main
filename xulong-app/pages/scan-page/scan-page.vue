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
            :title="currentInfo.title"
            :noInfo="noInfo"
            :src="currentInfo.imgSrc"
          />
        </div>
        <div v-if="state == 1">
          <card title="商品信息" :noInfo="noInfo" />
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
      noInfo: true,
      currentInfo: {
        title: "",
        desc: "",
        src: "",
      },
    };
  },
  onLoad() {
    barcodeModel.initScan((ret) => {});
  },
  mounted() {
    var globalEvent = uni.requireNativePlugin("globalEvent");
    globalEvent.addEventListener("iDataBarcodeEvent", (e) => {
      getTagInfoByCode({
        tagCode: e.barcode,
      }).then((res) => {
        var data = res.data;
        this.noInfo = false;
        this.currentInfo.title = data.tagCode.slice(10,data.tagCode.length-1);
        this.currentInfo.desc = data.tagCode;
        this.currentInfo.imgSrc = data.tagCode;
      });
    });
  },
  methods: {
    selectItme(key) {
      this.state = key;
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
