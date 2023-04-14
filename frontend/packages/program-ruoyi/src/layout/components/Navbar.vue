<template>
  <div class="navbar">
    <hamburger
      id="hamburger-container"
      :is-active="sidebar.opened"
      class="hamburger-container"
      @toggleClick="toggleSideBar"
    />

    <breadcrumb
      v-if="!topNav"
      id="breadcrumb-container"
      class="breadcrumb-container"
    />
    <top-nav v-if="topNav" id="topmenu-container" class="topmenu-container" />

    <div class="right-menu flex gc-4 align-center">
      <div class="relative flex gc-4 align-center">
        <a :href="langFile" download="lang.xlsx" class="text-12">{{ t['翻译文件'] }}</a>
        <el-button type="text" @click="translateFile.show = true">
          {{ t['更新翻译'] }}
        </el-button>
      </div>
      <el-dropdown trigger="click">
        <div class="cursor-pointer mr-4">
          <span>{{ t["语言选择"] }}</span>
          <i class="el-icon-arrow-down el-icon--right" />
        </div>
        <el-dropdown-menu slot="dropdown">
          <el-dropdown-item
            v-for="(item, key) in langMap"
            :key="key"
            @click.native="translate(item)"
          >
            {{ item.value }}
          </el-dropdown-item>
        </el-dropdown-menu>
      </el-dropdown>
      <el-dropdown
        class="avatar-container right-menu-item hover-effect"
        trigger="click"
      >
        <div class="avatar-wrapper">
          <el-avatar size="small" icon="el-icon-user-solid"></el-avatar>
        </div>
        <el-dropdown-menu slot="dropdown">
          <router-link to="/user/profile">
            <el-dropdown-item>{{ t["个人中心"] }}</el-dropdown-item>
          </router-link>
          <el-dropdown-item @click.native="setting = true">
            <span>{{ t["布局设置"] }}</span>
          </el-dropdown-item>
          <el-dropdown-item divided @click.native="logout">
            <span>{{ t["退出登录"] }}</span>
          </el-dropdown-item>
        </el-dropdown-menu>
      </el-dropdown>
    </div>
    <!-- 添加翻译 -->
    <el-dialog
      title="翻译"
      :visible.sync="translateFile.show"
      width="600px"
      @close="translateFile.show = false"
    >
      <div>
        <fileUpload
          path="/v2/sys/api/language"
          :file-type="['xls']"
          @input="uploadSuccess"
        />
      </div>
    </el-dialog>
  </div>
</template>

<script>
import { mapGetters } from "vuex";
import Breadcrumb from "@/components/Breadcrumb";
import TopNav from "@/components/TopNav";
import Hamburger from "@/components/Hamburger";
import { getVersion } from "@/api/index";
import { langList } from "../../i18n";
import { setItem } from "../../utils/storage";

import fileUpload from "../../components/FileUpload/index";

import { get } from "axios";

export default {
  components: {
    Breadcrumb,
    TopNav,
    Hamburger,
    fileUpload,
  },
  data() {
    return {
      version: "",
      langList,
      translateFile: {
        show: false,
      },
      t: null,
      langFile: `${process.env.VUE_APP_BASE_HOST}/epts-api/profile/download/NEW_LANGUAGE_FILE.xlsx`,
    };
  },
  created() {
    this.t = this.$t("系统主页");
    getVersion().then((res) => {
      this.version = res.data;
    });
  },
  computed: {
    ...mapGetters(["sidebar", "avatar", "device"]),
    setting: {
      get() {
        return this.$store.state.settings.showSettings;
      },
      set(val) {
        this.$store.dispatch("settings/changeSetting", {
          key: "showSettings",
          value: val,
        });
      },
    },
    topNav: {
      get() {
        return this.$store.state.settings.topNav;
      },
    },
    ...mapGetters(["langMap"]),
  },
  methods: {
    getLangFile() {
      getLangFile().then((res) => {
        console.log(res);
      });
    },
    uploadSuccess() {
      window.localStorage.setItem("lang", "");
      window.localStorage.setItem("langPackage", "");
      location.reload();
    },
    translate({ resource }) {
      get(resource).then((res) => {
        setItem("lang", resource);
        setItem("langPackage", JSON.stringify(res.data));
        location.reload();
      });
    },
    toggleSideBar() {
      this.$store.dispatch("app/toggleSideBar");
    },
    async logout() {
      this.$confirm("确定注销并退出系统吗？", "提示", {
        confirmButtonText: "确定",
        cancelButtonText: "取消",
        type: "warning",
      }).then(() => {
        this.$store.dispatch("LogOut").then(() => {
          location.href = "/";
        });
      });
    },
  },
};
</script>

<style lang="scss" scoped>
.navbar {
  height: 48px;
  overflow: hidden;
  position: relative;
  background: #fff;
  box-shadow: 0 1px 4px rgba(0, 21, 41, 0.08);

  .hamburger-container {
    line-height: 46px;
    height: 100%;
    float: left;
    cursor: pointer;
    -webkit-tap-highlight-color: transparent;

    &:hover {
      background: rgba(0, 0, 0, 0.025);
    }
  }

  .breadcrumb-container {
    float: left;
  }

  .topmenu-container {
    position: absolute;
    left: 50px;
  }

  .errLog-container {
    display: inline-block;
    vertical-align: top;
  }

  .right-menu {
    float: right;
    height: 100%;
    line-height: 50px;

    &:focus {
      outline: none;
    }

    .right-menu-item {
      display: inline-block;
      padding: 0 8px;
      height: 100%;
      font-size: 18px;
      color: #5a5e66;
      vertical-align: text-bottom;

      &.hover-effect {
        cursor: pointer;
        &:hover {
          background: rgba(0, 0, 0, 0.025);
        }
      }
    }

    .avatar-container {
      margin-right: 30px;

      .avatar-wrapper {
        margin-top: 5px;
        position: relative;

        .user-avatar {
          cursor: pointer;
          width: 40px;
          height: 40px;
          border-radius: 10px;
        }

        .el-icon-caret-bottom {
          cursor: pointer;
          position: absolute;
          right: -20px;
          top: 25px;
          font-size: 12px;
        }
      }
    }
  }
}
</style>
