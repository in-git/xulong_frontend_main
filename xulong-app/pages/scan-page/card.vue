<template>
  <div class="card flex flex-col gr-3">
    <div class="flex justify-between align-center">
      <div class="card-name">{{ title }}</div>
      <div class="rescan">重新扫描</div>
    </div>
    <div class="card-image">
      <img :src="src" alt="" />
    </div>
    <div class="flex justify-between">
      <div class="text-12 text-999">一些信息嘻嘻</div>
      <div>更多</div>
    </div>
  </div>
</template>

<script>
export default {
  props: ["title", "src"],
};
</script>

<style lang="scss" scoped>
$primary: #55abfa;
$danger: #ef64b7;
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
</style>
