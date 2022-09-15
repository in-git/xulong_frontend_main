<template>
  <div class="absolute preview-mask">
    <div class="inner flex flex-col justify-between">
      <div class="flex justify-between align-center">
        <div class="text-16 text-bold text-primary">预览图片</div>
        <!-- 关闭 -->
        <div>
          <el-button type="text" @click="closeThisPage"><i class="el-icon-close"></i></el-button>
        </div>
      </div>
      <ul class="flex justify-between info-list">
        <li>
          <span class="text-nowrap text-gray">模板名称</span>
          <input type="text" placeholder="模板名称" />
        </li>
        <li v-for="(item, n) in infoList" :key="n">
          <span class="text-gray">{{ item.text }}</span>
          <span>{{ item.value }}</span>
        </li>
      </ul>
      <!-- 图片 -->
      <div class="image-container">
        <img :src="preview.src" alt="">
      </div>
      <!-- 操作 -->
      <div class="flex justify-right">
        <div class="mr-4">
          <el-dropdown>
            <span class="el-dropdown-link">
              <el-button type="text" size="mini">
                <span>下载</span>
                <i class="el-icon-arrow-down el-icon--right"></i>
              </el-button>
            </span>
            <el-dropdown-menu slot="dropdown">
              <el-dropdown-item>下载成PNG</el-dropdown-item>
              <el-dropdown-item>下载成BMP</el-dropdown-item>
            </el-dropdown-menu>
          </el-dropdown>
        </div>
        <el-button type="primary" @click="closeThisPage" size="mini">
          <i class="el-icon-files"></i>
          <span>保存</span>
        </el-button>
      </div>
    </div>
  </div>
</template>

<script>
import { mapGetters } from 'vuex';
import { togglePreview } from '../mixin/addon.store';
export default {
  data() {
    return {
      infoList: [
        {
          text: "模板尺寸",
          value: "400*200",
        },
        {
          text: "模板颜色",
          value: "红色",
        },
      ],
    };
  },
  methods: {
    closeThisPage() {
      togglePreview.call(this);
    },
  },
  computed:{
    ...mapGetters(["preview"])
  }
};
</script>

<style lang="scss" scoped>
.preview-mask {
  left: 0;
  top: 0;
  width: 100%;
  height: 100%;
  background-color: #9999994f;
  z-index: 10;
  .inner {
    width: 900px;
    height: 650px;
    background-color: #f5f6f7;
    left: calc(50% - 450px);
    top: calc(50% - 300px);
    position: absolute;
    padding: 20px 100px;
    padding-top: 30px;
    border-radius: 5px;
  }
  .image-container {
    min-width: 640px;
    height: 400px;
    background-color: white;
  }
}
.text-primary {
  color: var(--primary);
}
.info-list {
  min-width: 640px;
  li {
    background-color: white;
    width: 180px;
    height: 40px;
    line-height: 40px;
    border-radius: 5px;
    text-align: center;
    display: flex;
    justify-content: space-around;
  }
  input {
    border: none;
    border-bottom: 1px solid #aaa;
    text-align: center;
    width: 80px;
  }
}
</style>