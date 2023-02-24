<template>
  <div class="x-button px-4" :class="klass">
    <button>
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
});

const klass = computed(() => {
  return [
    props.bg,
    filterBoolean(props.primary, "primary"),
    filterBoolean(props.dark, "dark"),
    filterBoolean(props.disabled, "disabled"),
    filterBoolean(props.block, "block"),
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
  button {
    outline: none;
    background: none;
    border: none;
    cursor: pointer;
  }
}

.primary {
  background-color: $primary;
  button {
    color: white;
  }
}
.dark {
  background-color: #333;
  button {
    color: white;
  }
}
.disabled {
  opacity: 0.8;
}
.block {
  width: 100%;
}
</style>
