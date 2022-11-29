<template>
  <div>
    <el-dialog
      title="操作指引"
      :visible.sync="dialogVisible"
      width="1200px"
      @close="close"
      :close-on-click-modal="false"
    >
      <el-tabs v-model="activeName" stretch tab-position="left">
        <el-tab-pane
          :label="item.title"
          :name="key + ''"
          v-for="(item, key) in list"
          :key="key"
        >
          <div class="item text-left">
            <div class="mb-4">
              <h1 class="mb-2">{{ item.title }}</h1>
              <div class="text-gray">{{ item.desc }}</div>
            </div>
            <el-divider></el-divider>
            <div>
              <img :src="item.img" alt="" />
            </div>
          </div>
        </el-tab-pane>
      </el-tabs>
    </el-dialog>
  </div>
</template>

<script>
export default {
  data() {
    return {
      dialogVisible: true,
      activeName: "0",
      list: [
        {
          title: "鼠标右键",
          desc: "可以快速解绑商品,删除价签,绑定",
          img: require("../assets/contextmenu.gif"),
        },
        {
          title: "基础操作",
          desc: "双击快速进入绑定界面",
          img: require("../assets/base.gif"),
        },
      ],
    };
  },
  methods: {
    close() {
      localStorage.setItem("persistence", true);
      console.log(this.$parent.help.show);
      this.$parent.help.show = false;
    },
  },
};
</script>

<style lang="scss" scoped>
.item {
  min-height: 600px;
  padding: 0 32px;
}
</style>
