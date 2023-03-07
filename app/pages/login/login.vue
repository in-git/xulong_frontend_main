<template>
  <div class="container">
    <div class="title"> 旭龙物联 </div>
    <div class="desc">
      <div> 欢迎来到旭龙物联价签 </div>
      <div> 管理系统 </div>
    </div>
    <div class="input input-account">
      <input type="text" placeholder="请输入账号" v-model="username" />
      <input type="password" placeholder="请输入密码" v-model="password" />
    </div>
    <div class="login" @click="login"> 登陆 </div>
    <div class="setting"> 设置门店登陆地址 </div>
    <div @click="goHome">进入主页</div>
  </div>
</template>

<script>
import { login } from "../../http/api.js";
export default {
  data() {
    return {
      // username: "super_xl",
      username: "gz001",
    //   password: "yQUukZiRveNrIvj",
      password: "430490",
      // password: "yQUukZiRveNrIvjP",
    };
  },
  mounted() {},
  methods: {
    login() {
      const token = uni.getStorageSync("token");
	  console.log(token,"token");
      if (token) {
        uni.navigateTo({
          url: "/pages/home/home",
        });
        return;
      }
      login({
        username: this.username,
        password: this.password,
      })
        .then((res) => {
          if (res.code == "500") {
            uni.showToast({
              title: "用户名或者密码错误",
            });
            return;
          }
          if (!res.data) {
            return;
          }

          uni.setStorageSync("token", res.data.token);
		  this.goHome()
        })
        .catch((err) => {
          console.log(err);
          uni.showToast({
            title: "错误",
          });
        });
    },
    goHome() {
      uni.navigateTo({
        url: "/pages/home/home",
        fail() {
          uni.showToast({
            title: "错误",
          });
        },
      });
    },
  },
};
</script>

<style lang="scss" scoped>
.container {
  padding: 140rpx 40rpx;
  background-color: #f5f5f5;
  height: 100vh;
  overflow: hidden;
  box-sizing: border-box;
  font-size: 14px;
}

.title {
  font-weight: bold;
  text-align: center;
  color: #333;
  font-size: 14px;
}

.desc {
  margin-top: 60rpx;
  color: #666;
  text-align: center;
  font-size: 14px;
}

.input {
  input {
    background-color: white;
    font-size: 14px;
    line-height: 72rpx;
    height: 32px;
    margin-top: 40rpx;
    padding: 6rpx 10px;
  }
}

.login {
  margin-top: 16px;
  text-align: center;
  background-color: #00a3e4;
  color: white;
  border-radius: 4px;
  height: 32px;
  line-height: 32px;
  cursor: pointer;
  font-size: 14px;
}

.setting {
  text-align: center;
  color: #666;
  margin-top: 16px;
}
</style>
