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
          <card
            :noInfo="templateInfo.noInfo"
            :title="templateInfo.title"
            :src="templateInfo.src"
            :desc="templateInfo.desc"
            v-if="templateInfo.id"
            comfirmText="保存下发"
            @onRescan="onRescan('templateInfo')"
            @onComfirm="saveAndSend()"
          >
            <template #comfirm>
              <div class="confirm">保存下发</div>
            </template>
          </card>
          <div v-else>
            <div class="text-666">模板列表</div>
            <ul class="template-list">
              <li v-for="item in templateList" @click="selectTemplate(item)">
                {{ item.templateName }}
              </li>
            </ul>
          </div>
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
        id: "",
        noInfo: true,
        detail: {},
      },
      goodsInfo: {
        title: "",
        desc: "",
        src: "",
        id: "",
        noInfo: true,
      },
      templateInfo: {
        title: "",
        desc: "",
        src: "",
        id: "",
        noInfo: true,
        templateList: [],
        resolutionId: "",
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
            this.tagInfo.detail = data;
            this.tagInfo.title = data.tagCode.slice(
              10,
              data.tagCode.length - 1
            );
            this.tagInfo.imgSrc = data.imgSrc;
            this.tagInfo.desc = data.goodsName || "未绑定";
            this.tagInfo.tagCode = data.tagCode;
            this.tagInfo.id = data.tagCode;
            this.getlistTemplate({
              resolutionId: data.resolutionId,
              pageSize: 100,
            });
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
            console.log(data);
            this.goodsInfo.noInfo = false;
            this.goodsInfo.imgSrc = data.goodsPhoto;
            this.goodsInfo.id = data.goodsId;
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
    getlistTemplate(params) {
      listTemplate(params).then((res) => {
        this.templateList = res.rows;
      });
    },
    selectItme(key) {
      this.state = key;
    },
    selectTemplate(item) {
      this.templateInfo.noInfo = false;
      this.templateInfo.title = item.templateName;
      this.templateInfo.desc = item.resolutionDesc;
      this.templateInfo.src = item.imgSrc;
      this.templateInfo.id = item.templateId;
    },
    onRescan(item) {
      for (const key in this[item]) {
        this[item][key] = "";
      }
    },
    onComfirm(state) {
      this.state = state;
      this.noInfo = true;
    },
    saveAndSend() {
      this.tagInfo.detail.goodsId = this.goodsInfo.id;
      this.tagInfo.detail.templateId = this.templateInfo.id;
      saveAndSend({
        ...this.tagInfo.detail,
      }).then((res) => {
        console.log("res", res);
        if(res.code ===200){
          uni.showToast({
            title:"成功下发"
          })
        }
      });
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
ul.template-list {
  max-height: 70vh;
  overflow-y: scroll;
  background-color: white;
  li {
    line-height: 32px;
    height: 32px;
    padding: 4px 8px;
    border-bottom: 1px solid #eee;
    margin-bottom: 4px;
  }
}
</style>
