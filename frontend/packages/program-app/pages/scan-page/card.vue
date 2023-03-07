<template>
  <div class="card flex flex-col gr-3" :class="{ 'no-info': noInfo }">
    <div class="flex justify-between align-center">
      <div class="card-name px-1">
        <span v-if="!noInfo">{{ title }}</span>
        <span v-else>暂无信息</span>
      </div>
      <div class="rescan" @click="$emit('onRescan')" >重置</div>
    </div>
    <div class="card-image" v-if="!noInfo && !failureLoaded">
      <img :src="src" alt="" @error="failureLoaded = !failureLoaded" />
    </div>

    <div class="card-image flex flex-s text-999" v-else-if="failureLoaded">
      加载失败或者没有该图片
    </div>
    <div class="card-image flex flex-s text-999" v-else>请扫描条码或二维码</div>
    <div class="flex justify-between footer">
      <div class="text-12 text-999" v-if="!noInfo">{{ desc }}</div>
      <div class="text-12 text-999" v-else>暂无信息</div>
    </div>
    <div class="confirm" v-if="!noInfo" @click="$emit('onComfirm')">{{comfirmText}}</div>
  </div>
</template>

<script>
export default {
  data() {
    return {
      failureLoaded: false,
    };
  },
  props: {
    title: {
      type: String,
      default: "-",
    },
    src: {
      type: String,
      default: "",
    },
    desc: {
      type: String,
      default: "-",
    },
    noInfo: {
      type: Boolean,
      default: false,
    },
    comfirmText:{
      type:String,
      default: '确定',
    }
  },
};
</script>

<style lang="scss" scoped>
$primary: #55abfa;
$danger: #ef64b7;
$gray: #eee;
$border-radius:4px;
.card {
  border-radius: 4px;
  padding: 16px;
  background-color: lighten(#55abfa, 24%);
  .card-name {
    white-space: nowrap;
    background-color: white;
    min-width: 90px;
    max-width: 200px;
    overflow: hidden;
    text-overflow: ellipsis;
    text-align: center;
    line-height: 32px;
    border-radius: 4px;
    color: $primary;
  }
  .rescan {
    color: $danger;
  }
  .card-image {
    height: 120px;
    background-color: white;
    border-radius: 4px;
  }
  img {
    width: 100%;
    height: 100%;
    object-fit: fill;
  }
}
.no-info {
  background-color: #eee;
  .card-image {
    background-color: #eee;
    border: 1px solid #666;
  }
  .rescan {
    color: #9999;
  }
  .footer {
    color: #9999;
  }
  .card-name {
    background-color: #f8f8f8;
    color: black;
  }
}
.confirm {
  line-height: 32px;
  text-align: center;
  border-radius: $border-radius;
  border: 1px solid $primary;
  color: white;
  background-color: $primary;
}
</style>
