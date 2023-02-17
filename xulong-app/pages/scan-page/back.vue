<template>
  <view>
    <x-container title="快速绑定">
      <uni-card title="绑定价签" margin="10rpx 0px" padding="0px">
        <view class="photo-container">
          <view
            class="flex flex-s"
            @click="scanDeviceCode"
            v-if="!tagInfo.tagCode"
          >
            <uni-icons type="plus-filled" size="48"></uni-icons>
          </view>
          <view class="flex flex-s h-100" v-else>
            <uni-card :title="tagInfo.tagCode" margin="0px">
              <uni-list>
                <uni-list-item
                  title="价签颜色"
                  :rightText="tagInfo.tagColor"
                ></uni-list-item>
                <uni-list-item
                  title="绑定的商品"
                  :rightText="tagInfo.goodsName"
                ></uni-list-item>
              </uni-list>
              <template #actions>
                <view class="text-center">
                  <button size="mini" @click="scanDeviceCode">重新扫描</button>
                </view>
              </template>
            </uni-card>
          </view>
        </view>
      </uni-card>

      <uni-card title="绑定商品" margin="10rpx 0px">
        <view class="photo-container">
          <view
            class="flex flex-s h-100"
            @click="scanGoodsCode"
            v-if="!tagInfo.goodsId"
          >
            <uni-icons type="plus-filled" size="48"></uni-icons>
          </view>
          <view class="flex flex-s h-100" v-else>
            <uni-card :title="goodsInfo.goodsName" margin="0px">
              <uni-list>
                <uni-list-item
                  title="零售价"
                  :rightText="goodsInfo.retailPrice + ''"
                ></uni-list-item>
                <uni-list-item
                  title="促销价"
                  :rightText="goodsInfo.salePrice + ''"
                ></uni-list-item>
                <uni-list-item
                  title="会员价"
                  :rightText="goodsInfo.memberPrice + ''"
                ></uni-list-item>
              </uni-list>
              <template #actions>
                <view class="text-center">
                  <button size="mini" @click="scanGoodsCode">重新扫描</button>
                </view>
              </template>
            </uni-card>
          </view>
        </view>
      </uni-card>
      <view>
        <view class="py-3">
          <uni-title type="h3" title="选择模板"></uni-title>
          <uni-data-select
            placeholder="选择模板"
            clear
            v-model="tagInfo.templateId"
            :localdata="templateOptions"
            @change="selectTemplate"
          >
          </uni-data-select>
        </view>
      </view>
      <uni-card
        margin="10rpx 0px"
        class="text-center preview-card"
        title="预览图"
      >
        <view class="flex flex-s">
          <uni-icons
            type="image-filled"
            size="60"
            v-if="!tagInfo.imgSrc"
          ></uni-icons>
          <image :src="tagInfo.imgSrc" mode="aspectFit" v-else></image>
        </view>
      </uni-card>

      <button class="save flex flex-s" @click="saveAndSend">下发</button>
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

var barcodeModel = uni.requireNativePlugin("iData-BarcodePlugin-BarcodeModule");
const modal = uni.requireNativePlugin("modal");

export default {
  data() {
    return {
      // 扫描到设备的码
      templateOptions: [],
      tagInfo: {
        templateId: "",
        goodsId: "",
        tagCode: "",
        type: "",
      },
      goodsInfo: {},
    };
  },
  onLoad() {
    barcodeModel.initScan((ret) => {});
  },
  mounted() {
    this.getlistTemplate();
    var globalEvent = uni.requireNativePlugin("globalEvent");
    globalEvent.addEventListener("iDataBarcodeEvent", (e) => {
      var { barcode } = e;

      // 如果是价签
      if (this.tagInfo.type == "tag") {
        getTagInfoByCode({
          tagCode: barcode,
        }).then((res) => {
          var data = res.data;
          if (!!data) {
            this.tagInfo = data;
            // 查询商品信息
            getGoods(this.tagInfo.goodsId).then((data) => {
              console.log(data);
              this.goodsInfo = data.data;
            });
          }
          // 如果没有查询到信息
          if (!data) {
            this.tagInfo.imgSrc = "";
          }
        });
        this.tagInfo.tagCode = barcode + "";
      }

      // 如果是商品
      else if (this.tagInfo.type == "goods") {
        this.tagInfo.goodsId = barcode + "";
        findGoodsByBarcode({
          barCode: barcode,
        }).then((res) => {
          if (!res.data) {
            uni.showToast({
              title: "没有找到商品",
            });
            return;
          }
          this.goodsInfo = res.data;
          console.log(res);
        });
      }

      // modal.toast({
      // 	message: "收到条码：" + barcode,
      // 	duration: 1.5
      // });
    });
  },
  methods: {
    getlistTemplate() {
      listTemplate().then((res) => {
        var templateList = res.rows;
        templateList.forEach((templateItem) => {
          this.templateOptions.push({
            value: templateItem.templateId,
            text: templateItem.templateName,
          });
        });
      });
    },

    // 选择模板
    selectTemplate(item) {
      this.tagInfo.templateId = item;
      if (!this.tagInfo.tagCode) {
        uni.showToast({
          title: "未选择价签",
        });
        return;
      }

      clickTplPreviewWithGoods(this.tagInfo).then((res) => {
        this.tagInfo.imgSrc = res.data;
      });
    },
    // 扫描到价签后,获取当下价签的数据
    scanDeviceCode() {
      this.tagInfo.type = "tag";
      barcodeModel.scanStart((ret) => {});
    },
    // 扫描商品
    scanGoodsCode() {
      this.tagInfo.type = "goods";
      barcodeModel.scanStart(() => {});
    },
    saveAndSend() {
      saveAndSend(this.tagInfo)
        .then((res) => {
          if (res.code === 200) {
            uni.showToast({
              title: "下发成功",
            });
            uni.navigateTo({
              url: "/pages/home/home",
            });
            return;
          }
        })
        .catch((err) => {
          console.log(err);
        });
    },
  },
};
</script>

<style lang="scss">
.photo-container {
  min-height: 300rpx;
}

.preview-card {
  min-height: 300rpx;
}

.save {
  height: 80rpx;
}
</style>
