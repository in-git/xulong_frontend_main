<template>
  <div class="_flex_position_ flex justify-center">
    <ul class="flex flex-wrap p-1 flex-s">
      <li
        v-for="(item, k) in list"
        :key="k"
        :class="{ active: item.value === active }"
        @click="change(item)"
        class="cursor-pointer"
      >
        <el-tooltip
          class="item"
          effect="dark"
          :content="item.desc"
          placement="top-end"
        >
          <div class="w-100 h-100"></div>
        </el-tooltip>
      </li>
    </ul>
  </div>
</template>

<script>
export default {
  methods: {
    change(item) {
      this.$emit("update:position", item.value);
    },
  },
  props: {
    active: {
      type: String,
      default: () => "flex-s",
    },
  },
  data() {
    return {
      list: [
        {
          desc: "上左",
          value: "flex-q",
        },
        {
          desc: "上中",
          value: "flex-w",
        },
        {
          desc: "上右",
          value: "flex-e",
        },
        {
          desc: "左",
          value: "flex-a",
        },
        {
          desc: "中",
          value: "flex-s",
        },
        {
          desc: "右",
          value: "flex-d",
        },
        {
          desc: "下左",
          value: "flex-z",
        },
        {
          desc: "下中",
          value: "flex-x",
        },
        {
          desc: "下右",
          value: "flex-c",
        },
      ],
    };
  },
};
</script>

<style lang="scss" scoped>
li {
  $li-ww: 25px;
  width: $li-ww;
  height: $li-ww;
  border-radius: 50%;
  background-color: #fff;
  transform: scale(0.9);
}
._flex_position_ {
  background-color: #eee;
  border-radius: 5px;
  $ww: 130px;
  width: $ww;
  height: $ww;
}
ul {
  width: 100%;
  row-gap: calc((120px - 25px * 3) / 3);
  column-gap: calc((120px - 25px * 3) / 3);
}
.active {
  transform: scale(1.01);
  background-color: var(--primary);

  &::before {
    $ww: 50%;
    content: "";
    position: absolute;
    width: $ww;
    height: $ww;
    border-radius: 50%;
    border: 3px solid #fff;
    background-color: white;
    left: calc(25%);
    top: calc(25%);
  }
}
</style>