<template>
  <div>
    <div class="_help_ absolute cursor-pointer">
      <img
        src="../image/help.svg"
        draggable="false"
        alt="help"
        @click="show = !show"
      />
    </div>

    <div class="help-info absolute" v-if="show">
      <div
        class="close cursor-pointer flex justify-right"
        @click="show = !show"
      >
        <img
          src="../image/close.svg"
          draggable="false"
          alt="close"
          width="20px"
        />
      </div>

      <div class="flex justify-between">
        <ul v-for="(item, key) in comHelpList" :key="key">
          <li class="flex align-center mb-2" v-for="(v, k) in item" :key="k">
            <div class="flex justify-between w-100 align-center">
              <div class="flex flex-1">
                <div
                  class="key mr-2"
                  v-text="m"
                  v-for="(m, n) in v.keys"
                  :key="n"
                ></div>
              </div>
              <div
                class="desc flex-1 text-left text-nowrap"
                v-text="v.desc"
              ></div>
            </div>
          </li>
        </ul>
      </div>

      <div class="flex justify-right py-2">
        <div>下一页</div>
      </div>
    </div>
  </div>
</template>

<script>
import { keyMap } from "../data/keymap";
export default {
  data() {
    return {
      show: false,
    };
  },
  mounted() {},
  computed: {
    comHelpList() {
      let list = [];
      var map = keyMap();
      let index = 0;
      const LENGTH = 5; /* 动态调整 */
      var tempList = [];
      for (const key in map) {
        if (++index % LENGTH === 0) {
          list.push(tempList);
          tempList = [];
        }
        tempList.push({
          keys: map[key]["keys"],
          desc: map[key]["desc"],
        });
      }
      return list;
    },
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
  background-color: #333;
  border-top-left-radius: 20px;
  border-top-right-radius: 20px;
  padding: 20px 40px 10px;
  color: white;
  flex: 1;
  .key {
    border: 1px solid #fff;
    line-height: 25px;
    padding: 0 5px;
    width: 40px;
    text-align: center;
    border-radius: 5px;
  }
  li {
    min-width: 320px;
  }
}
.close {
  line-height: 30px;
  height: 30px;
}
</style>