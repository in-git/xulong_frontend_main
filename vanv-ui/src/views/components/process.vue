<template>
  <div class="x-process flex-s flex" v-if="process.show">
    <div class="inner flex justify-center">
      <el-card class="box-card w-100" shadow="never">
        <div slot="header" class="flex justify-between align-center">
          <span class="text-16 text-bold">下发过程</span>
          <el-button type="text">操作按钮</el-button>
        </div>
        <div class="text-center loading">
          <div class="text-24 mb-8 text-gray">正在下发中</div>
          <i class="el-icon-loading text-48 text-info"></i>
        </div>
        <div class="flex justify-center steps">
          <el-steps
            :active="process.current"
            align-center
            finish-status="success"
            :space="400"
          >
            <el-step
              v-for="(item, k) in stepList"
              :key="k"
              :title="item.title"
              :description="item.desc"
            ></el-step>
          </el-steps>
        </div>
      </el-card>
    </div>
  </div>
</template>

<script>
import { mapGetters } from "vuex";

export default {
  data() {
    return {
      show: false,
      stepList: [
        {
          title: "上传",
          desc: "将消息发送给后端",
        },
        {
          title: "下发",
          desc: "后端将消息发送给网关",
        },
        {
          title: "刷新",
          desc: "刷新价签上的图片",
        },
        {
          title: "完成",
          desc: "已经完成整个流程",
        },
      ],
      current: 1,
    };
  },
  computed: {
    ...mapGetters(["process"]),
  },
};
</script>
<style lang="scss" scoped>
.x-process {
  z-index: 100;
  position: fixed;
  width: 100vw;
  left: 0;
  top: 0;
  height: 100vh;
  background-color: #5e5e5e86;
  .inner {
    width: 40%;
    height: 400px;
    background-color: white;
  }
}
.loading {
  width: 150px;
  height: 150px;
  text-align: center;
  margin: auto;
}
.steps{
  padding: 20px 0;
}
</style>