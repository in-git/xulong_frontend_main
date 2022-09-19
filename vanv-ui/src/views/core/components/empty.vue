<template>
  <div class="text-center">
    <img src="../image/empty.svg" class="w-60" alt="" />
    <div class="text-gray text-bold mt-4" v-text="desc"></div>
  </div>
</template>

<script>
export default {
  props:{
    desc:{
      type:String,
      default:()=>"没有选择图形"
    }
  }
};
</script>

<style>
</style>