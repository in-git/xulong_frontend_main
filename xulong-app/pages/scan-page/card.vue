<template>
  <div class="card flex flex-col gr-3" :class="{ 'no-info': noInfo }">
    <div class="flex justify-between align-center">
      <div class="card-name">
        <span v-if="!noInfo">{{ title }}</span>
        <span v-else>---</span>
      </div>
      <div class="rescan">重新扫描</div>
    </div>
    <div class="card-image" v-if="!noInfo">
      <img :src="src" alt="" />
    </div>
    <div class="card-image flex flex-s text-999" v-else>请扫描条码或二维码</div>
    <div class="flex justify-between footer">
      <div class="text-12 text-999" v-if="!noInfo">{{ desc }}</div>
      <div class="text-12 text-999" v-else>----</div>
      <div>更多</div>
    </div>
  </div>
</template>

<script>
export default {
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
  },
};
</script>

<style lang="scss" scoped>
$primary: #55abfa;
$danger: #ef64b7;
$gray: #eee;
.card {
  border-radius: 16px;
  padding: 16px;
  background-color: lighten(#55abfa, 24%);
  .card-name {
    background-color: $primary;
    width: 120px;
    text-align: center;
    line-height: 32px;
    border-radius: 16px;
    color: white;
  }
  .rescan {
    color: $danger;
  }
  .card-image {
    height: 120px;
    background-color: white;
    border-radius: 16px;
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
    background-color: #666;
  }
}
</style>
