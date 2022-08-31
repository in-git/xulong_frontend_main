<template>
  <div>
    <!--  -->
    <v-item>
      <template #title>
        <el-tooltip
          class="item"
          effect="dark"
          content="输入文字自动刷新二维码"
          placement="top-start"
        >
          <span>
            <i class="el-icon-warning-outline mr-1"></i>
            <span>文字</span>
          </span>
        </el-tooltip>
      </template>
      <el-input
        placeholder="请输入二维码信息"
        :disabled="true"
        size="mini"
        v-model="qrConfig.text"
      ></el-input>
    </v-item>

    <v-item>
      <template #title>背景颜色</template>
      <el-select
        v-model="qrConfig.colorLight"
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
    </v-item>

    <v-item>
      <template #title>点的颜色</template>
      <el-select
        v-model="qrConfig.colorDark"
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
    </v-item>

    <div
      class="qrcode"
      ref="qrCodeUrl"
      :key="qrConfig.text"
      v-show="false"
    ></div>
  </div>
</template>

<script>
import vTitle from "../../component/v-title.vue";
import { mapGetters } from "vuex";
import { setShapeInfo } from "../../mixin/store.utils";
import { colorList } from "../../basedata/baseconfig";
// import QRCode from "qrcodejs2";
import VItem from "../../component/v-item.vue";
export default {
  components: { vTitle, VItem },
  name: "x-qrcode",
  data() {
    return {
      /* 二维码配置 */
      qrConfig: {
        text: "1234",
        /*  背景颜色 */
        colorLight: "white",
        /* 前景色 */
        colorDark: "black",
        size: 50,
      },
      colorList,
    };
  },
  updated() {
    this.creatQrCode();
  },
  methods: {
    creatQrCode() {
      this.$nextTick(() => {
        try {
          var qrCodeUrl = this.$refs.qrCodeUrl;
          new QRCode(this.$refs.qrCodeUrl, this.qrConfig);

          var image = qrCodeUrl.querySelector("img");

          image.onload = () => {
            qrCodeUrl.style.width = this.qrConfig.size + "px";
            qrCodeUrl.style.height = this.qrConfig.size + "px";
            setShapeInfo.call(this, "src", image.src);
            setShapeInfo.call(this, "qrConfig", this.qrConfig);
            qrCodeUrl.innerHTML = "";
          };
        } catch (e) {
          console.log(e);
        }
      });
    },
  },
  computed: {
    ...mapGetters(["templateJSON", "active", "activeObject"]),
  },
  watch: {
    "qrConfig.text": {
      handler(value) {
        this.qrConfig.text = value;
        this.creatQrCode();
      },
      immediate: true,
    },
    "qrConfig.colorLight": {
      handler(value) {
        this.qrConfig.colorLight = value;
        this.creatQrCode();
      },
      immediate: true,
    },
    "qrConfig.colorDark": {
      handler(value) {
        this.qrConfig.colorDark = value;
        this.creatQrCode();
      },
    },
  },
};
</script>

<style lang="scss" scoped>
.qrcode {
  position: fixed;
  top: -1000%;
  left: 200px;
  overflow: hidden;
}
</style>