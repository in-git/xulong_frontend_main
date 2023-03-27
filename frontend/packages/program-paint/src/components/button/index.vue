<template>
  <div class="x-button px-16 inline-flex flex-s cursor-pointer" :class="klass">
    <button :disabled="disabled" :style="style">
      <slot></slot>
    </button>
  </div>
</template>

<script setup lang="ts">
import { filterBoolean } from "@/utils/utils";
import { computed } from "vue";

/**
 * todo:
 *
 * */
const props = defineProps({
  bg: String,
  primary: Boolean,
  dark: Boolean,
  disabled: Boolean,
  block: Boolean,
  link: Boolean,
  pink: Boolean,
  text: Boolean,
  form: Boolean,
  red: Boolean,
  noborder: Boolean,
  warning: Boolean,
  large: Boolean,
  color:String
});

const style = computed(() => {
  return {
    color:props.color
  }
})

const klass = computed(() => {
  return [
    props.bg,
    filterBoolean(props.primary, "primary"),
    filterBoolean(props.dark, "dark"),
    filterBoolean(props.disabled, "disabled"),
    filterBoolean(props.block, "block"),
    filterBoolean(props.link, "link"),
    filterBoolean(props.pink, "pink"),
    filterBoolean(props.red, "red"),
    filterBoolean(props.text, "text"),
    filterBoolean(props.form, "form"),
    filterBoolean(props.noborder, "no-border"),
    filterBoolean(props.warning, "warning"),
    filterBoolean(props.large, "button-large"),
  ];
});
</script>
<script lang="ts">
/**
 * todo:
 *
 * */
export default {
  name: "x-button",
};
</script>

<style lang="scss" scoped>
.x-button {
  line-height: 24px;
  height: 24px;
  display: inline-block;
  text-align: center;
  border-radius: 4px;
  border: 1px solid #eee;
  color: #333;
  font-size: 12px;
  vertical-align: middle;
  button {
    outline: none;
    background: none;
    display: inline-block;
    vertical-align: middle;
    height: 100%;
    border: none;
    cursor: pointer;
    font-size: 12px;
    padding: 0;
    line-height: 20px;
    &:active {
      border: none;
    }
    vertical-align: text-bottom;
  }
}

.primary {
  background-color: $primary;
  button {
    color: white;
  }
  &:hover {
    background-color: $primary;
  }
}
.pink {
  background-color: $pink;
  button {
    color: white;
  }
  &:hover {
    background-color: $pink;
  }
}
.red {
  background-color: $red;
  button {
    color: white;
  }
  &:hover {
    background-color: $red;
  }
}
.dark {
  background-color: #333;
  button {
    color: white;
  }
}
.disabled {
  opacity: 0.6;
  button {
    cursor: not-allowed !important;
  }
}
.block {
  width: 100%;
}
.link {
  border: none;
  padding: 0 !important;
  button {
    color: $primary;
  }
}
.warning {
  border-color: $warning;
  button {
    color: #ffdfab;
  }
}
.text {
  border: none;
}
.form {
  height: $item-height;
  line-height: $item-height;
  padding: 0 8px;
}
.no-border {
  border-color: transparent;
}
.button-large {
  line-height: 30px;
  height: 30px;
}
</style>
