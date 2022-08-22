<template>
  <div class="color-picker">
    <div class="title" v-text="title"></div>
    <ul :class="[horizontal?'horizontal':'']">
      <li
        class="px-2 d-flex justify-content-between cursor-pointer mb-2 shadow-sm"
        v-for="(v,k) in colorList"
        :class="{active:k === active}"
        :key="k"
        @click="selectColor(v,k)"
      >
        <span v-text="v.text" class="mr-2"></span>
        <span
          class="color d-inline-flex justify-content-center align-items-center"
          :class="[v.class]"
        >
          <i class="el-icon-check text-active" v-if="active === k"></i>
        </span>
      </li>
    </ul>
  </div>
</template>

<script>
export default {
  props: {
    title: {
      type: String,
      default: "颜色",
    },
    horizontal: {
      type: Boolean,
      default: false,
    },
  },
  data() {
    return {
      colorList: [
        {
          text: "红色",
          value: 0,
          class: "red",
        },
        {
          text: "黑色",
          value: 1,
          class: "black",
        },
        {
          text: "白色",
          value: 2,
          class: "white",
        },
        {
          text: "透明",
          value: 2,
          class: "transparent",
        },
      ],
      active: 2,
    };
  },
  methods: {
    selectColor(v,k) {
      this.active = k;
      this.$emit("update:color",v)
    },
  },
};
</script>

<style lang="scss" scoped>

.title {
  margin-bottom: var(--content-padding);
  color: var(--title-color);
  font-size: 14px;
  font-weight: bold;
}
ul.horizontal {
  display: flex;
  justify-content: space-between;
}
ul {
  font-size: 12px;
  li {
    padding: 5px 10px;
    border-radius: 4px;
    border: 1px dashed var(--secondary);
    white-space: nowrap;
    display: inline-flex;
    justify-content: center;
    align-items: center;
    &:last-child {
      margin: 0;
    }
  }
  .color {
    background-color: var(--red);
    display: inline-block;
    $wh: 15px;
    width: $wh;
    height: $wh;
    border-radius: 50%;
  }
  .red {
    background-color: var(--red);
    color: var(--red);
  }
  .black {
    background-color: var(--black);
    color: var(--black);
  }
  .white {
    background-color: var(--white);
    border: 1px solid var(--black);
  }
  .transparent {
    background-color: transparent;
    border: 1px solid var(--black);
  }
  .active {
    background-color: var(--primary);
    color: var(--white);
  }
}
.text-active {
  color: #ccd5ae;
  font-weight: bold;
}
</style>