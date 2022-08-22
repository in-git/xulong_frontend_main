<template>
  <div>
    <VItem>
      <template #title>条码位数</template>
      <div class="d-flex">
        <el-input
          placeholder="请输入条码位数"
          size="mini"
          v-model="barcodeConfig.bartext"
          @keydown.enter="createBarcode"
          :disabled="true"
        ></el-input>
      </div>
    </VItem>

    <VItem>
      <template #title>线条颜色</template>
      <el-select
        v-model="barcodeConfig.lineColor"
        placeholder="请选择"
        size="mini"
        class="w-100"
      >
        <el-option
          v-for="item in colorList"
          :key="item.value"
          :label="item.label"
          :value="item.value"
        >
        </el-option>
      </el-select>
    </VItem>

    <VItem>
      <template #title>背景颜色</template>
      <el-select
        v-model="barcodeConfig.bgcolor"
        placeholder="请选择"
        size="mini"
        class="w-100"
      >
        <el-option
          v-for="item in colorList"
          :key="item.value"
          :label="item.label"
          :value="item.value"
        >
        </el-option>
      </el-select>
    </VItem>

    <VItem>
      <template #title>显示文字</template>
      <el-switch
        v-model="barcodeConfig.showText"
        active-color="#13ce66"
        inactive-color="#219ebc"
      >
      </el-switch>
    </VItem>

    <VItem>
      <el-button @click="createBarcode" size="mini" class="w-100"
        >确定</el-button
      >
    </VItem>
    <div hidden v-show="true">
      <img draggable="false" id="barcode" />
    </div>
  </div>
</template>

<script>
import { mapGetters } from "vuex";
import { colorList } from "../../basedata/baseconfig";
import vTitle from "../../component/v-title.vue";
import { $onResize } from "../../mixin/emit.utils";
import { setAttrById, setShapeInfo } from "../../mixin/store.utils";
import VItem from "../../component/v-item.vue";
var JsBarcode = require("jsbarcode");
export default {
  components: { vTitle, VItem },
  computed: {
    ...mapGetters(["templateJSON", "active", "activeObject"]),
  },
  name: "x-barcode",
  data() {
    return {
      /* 线颜色 */
      colorList,
      /* 条形码配置 */
      barcodeConfig: {
        bgcolor: "white",
        showText: false,
        bartext: "13",
        lineColor: "black",
        width: 2,
        height: 40,
        maring: 0,
        padding: 0,
        fontSize: 12,
      },
    };
  },
  methods: {
    /*    1.创建二维码    */
    createBarcode() {
      var { showText, bgcolor, lineColor, width, height, fontSize } =
        this.barcodeConfig;
      let text = "";
      for (let index = 0; index < this.barcodeConfig.bartext; index++) {
        text += 1;
      }
      JsBarcode("#barcode", text, {
        // format: "auto",
        width,
        height,
        displayValue: showText,
        background: bgcolor,
        lineColor: lineColor,
        fontSize,
        margin: 0,
        padding: 0,
      });
      var barcode = document.querySelector("#barcode");
      barcode.onload = () => {
        /* 把整个配置都给传送过去，重要 */
        var { id } = this.activeObject;

        setAttrById.call(this, id, "barcodeConfig", this.barcodeConfig);
        setAttrById.call(this, id, "width", barcode.width);
        setAttrById.call(this, id, "height", barcode.height);
        setAttrById.call(this, id, "src", barcode.src);
      };
    },
    onResize(config) {
      this.barcodeConfig.height = config.height ;
      var width = Math.floor(config.width / 70);
      if (width - 1 > 0) {
        this.barcodeConfig.width = ((config.width / 75) % 10) - 1;
        let clearFlag = null;
        function debounce(func) {
          return (function () {
            clearTimeout(clearFlag);
            clearFlag = setTimeout(() => {
              func.call(this);
            }, 500);
          })();
        }
        debounce(this.createBarcode);
      }
    },
  },
  mounted() {
    this.createBarcode();
    $onResize.call(this, this.onResize);
  },
  watch: {
    "barcodeConfig.bgcolor"() {
      this.createBarcode();
    },
    "barcodeConfig.lineColor"() {
      this.createBarcode();
    },
    "barcodeConfig.showText"() {
      setShapeInfo.call(this, "heigth", this.barcodeConfig.height);
      this.createBarcode();
    },
    activeObject: {
      handler() {
        this.createBarcode();
      },
    },
  },
};
</script>

<style>
#barcode {
  position: fixed;
  bottom: 1000%;
}
</style>
