<template>
  <div class="x-process flex-s flex">
    <div class="inner flex justify-center">
      <el-card class="box-card w-100" shadow="never" v-if="!finished">
        <div slot="header" class="flex justify-between align-center">
          <span class="text-16 text-bold">下发过程</span>
          <el-button
            @click="closeProcess"
            icon="el-icon-close"
            circle
          ></el-button>
        </div>
        <div class="text-center loading">
          <div class="text-24 mb-8 text-gray">正在下发中</div>
          <i class="el-icon-loading text-48 text-green"></i>
        </div>
        <div class="flex justify-center steps">
          <el-steps
            :active="current"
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
      <el-card v-else class="w-100">
        <div slot="header" class="flex justify-between align-center">
          <div class="text-bold text-16">下发状态</div>
          <el-button
            @click="closeProcess"
            icon="el-icon-close"
            circle
          ></el-button>
        </div>
        <div class="text-center flex flex-s flex-col h-100">
          <img src="../../assets/images/success.svg" alt="success" width="100"/>
          <div class="mt-8">
            <el-button type="text">模板编辑</el-button>
            <el-button type="text">保存下发</el-button>
          </div>
        </div>
      </el-card>
    </div>
  </div>
</template>

<script>
import { mapGetters } from "vuex";
import { closeProcess } from "../core/mixin/addon.store";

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
      finished: false,
    };
  },
  computed: {
    ...mapGetters(["process"]),
  },
  mounted() {
    var stop = setInterval(() => {
      if (this.current == 4) {
        clearInterval(stop);
        this.current = 1;
        this.finished = true;
      } else {
        this.current++;
      }
    }, 1000);
  },
  methods: {
    closeProcess() {
      closeProcess.call(this);
    },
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
    min-width: 600px;
  }
}
.loading {
  width: 150px;
  height: 150px;
  text-align: center;
  margin: auto;
}
.steps {
  padding: 20px 0;
}
</style>