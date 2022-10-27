<template>
  <div class="bantch-template fixed flex flex-s">
    <div class="inner">
      <el-card class="box-card" shadow="nerver" style="height: 70vh">
        <div slot="header" class="flex align-center justify-between">
          <div>
            <span class="mr-4 text-bold text-16">批量更新</span>
          </div>
          <el-button type="text">操作按钮</el-button>
        </div>

        <el-tabs v-model="activeName" style="height: 100%">
          <el-tab-pane label="批量绑定模板" name="first">
            <!-- 模板 -->
            <div class="flex gc-4">
              <div class="template-image-list px-4">
                <div v-for="(item, k) in templateList" :key="k">
                  <el-card>
                    <div
                      slot="header"
                      class="flex align-center justify-between"
                    >
                      <div>
                        <span v-text="item.templateName"></span>
                      </div>
                    </div>
                    <el-image :src="item.imgSrc"></el-image>
                  </el-card>
                </div>
              </div>
              <!-- 中间 -->
              <div class="template flex-1 flex-col">
                <div class="flex-1">
                  <el-card v-for="(item, k) in tagList" :key="k">
                    <div
                      slot="header"
                      class="flex align-center justify-between"
                    >
                      <div>
                        <span v-text="item.tagCode"></span>
                      </div>
                    </div>
                  </el-card>
                </div>
                <div class="flex">1</div>
              </div>
            </div>
          </el-tab-pane>
          <el-tab-pane label="批量绑定商品" name="second">
            批量绑定商品
          </el-tab-pane>
        </el-tabs>
      </el-card>
    </div>
  </div>
</template>

<script>
import { listTemplate } from "@/api/template/template";
export default {
  props: {
    tagList: {
      type: [Array],
    },
  },
  data() {
    return {
      activeName: "first",
      templateList: [],
    };
  },
  mounted() {
    console.log(this.tagList);
    listTemplate().then((res) => {
      this.templateList = res.rows;
    });
  },
};
</script>

<style lang="scss" scoped>
.bantch-template {
  background-color: #4b4b4bdc;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
  z-index: 10;
  .inner {
    width: 60vw;
    background-color: white;
    border-radius: 5px;
  }
}
.template-image-list {
  display: grid;
  grid-template-columns: 200px;
  row-gap: 20px;
  max-height: 55vh;
  overflow-y: scroll;
}
</style>