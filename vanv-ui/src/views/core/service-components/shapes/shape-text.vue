<template>
  <div>
    <div class="text-bold">基础配置</div>
    <ul class="flex justify-between font-style my-4 py-1 px-4">
      <li class="flex align-center cursor-pointer" v-for="(v, k) in fontStyle" :key="k" @click="v.actions()" >
        <img :src="v.img" width="24px" alt="" />
      </li>
    </ul>
  </div>
</template>

<script>
import { mapGetters } from 'vuex';
import configPanel from "../../components/config-panel.vue";
import { bold } from "../../mixin/font.store";
export default {
  components: { configPanel },
  data() {
    return {
      fontStyle: [
        {
          img: require("../../image/font/b.svg"),
          desc: "加粗",
          actions: () => {
            bold.call(this);
          },
        },
      ],
    };
  },
  computed:{
    ...mapGetters(["active","id","templateList"])
  }
};
</script>

<style lang="scss" scoped>
.font-style {
  background-color: #333;
  border-radius: 5px;
}
</style>