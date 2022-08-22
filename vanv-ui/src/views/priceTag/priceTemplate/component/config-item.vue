<template>
  <div>
    <div class="vh-between">
      <div class="text" v-text="title"></div>
      <div class="config-item p-2">
        <slot></slot>
      </div>
    </div>
  </div>
</template>

<script>
export default {
  props: {
    title: String,
  },
};
</script>

<style lang="scss" scoped>
.config-item {
  flex: 1;
  background-color: #252525;
  border-radius: 5px;
}
.text {
  width: 100px;
  text-align: center;
}

</style>
