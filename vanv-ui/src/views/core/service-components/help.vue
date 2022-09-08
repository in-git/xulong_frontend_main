<template>
  <div>
    <div class="_help_ absolute cursor-pointer">
      <img src="../image/help.svg" alt="help" @click="show = !show" />
    </div>

    <div class="help-info absolute" v-if="show">
        <div class="absolute close cursor-pointer" @click="show = !show">
            <img src="../image/close.svg" alt="close">
        </div>
      <ul></ul>
    </div>
  </div>
</template>

<script>
export default {
  data() {
    return {
      show: false,
    };
  },
};
</script>

<style lang="scss" scoped>
._help_ {
  right: 100px;
  bottom: 50px;
}
.help-info {
  width: 100%;
  left: 0;
  bottom: 0;
  height: 200px;
  background-color: #333;
  border-top-left-radius: 20px;
  border-top-right-radius: 20px;
}
.close{
    right: 20px;
    top: 10px;
}
</style>