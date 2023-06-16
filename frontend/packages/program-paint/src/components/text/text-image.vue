<template>
  <div class="inline text-image">
    <span class="text-image-img flex-s mr-2" :style="style">
      {{ text?.charAt(0) }}
    </span>
    {{ text }}
  </div>
</template>

<script setup lang="ts">
import { randomNumber } from "@/utils/utils";
import { computed, CSSProperties } from "vue";

const colorList = ["#ff6b35", "#f7c59f", "#1c2541", "#004e89", "#1a659e"];
const props = defineProps({
  text: {
    type: String,
    default: "A",
  },
  active: Boolean,
});

const style = computed((): CSSProperties => {
  var index = randomNumber(0, colorList.length - 1);
  var backgroundColor = colorList[index];
  if (props.active) {
    return {
      backgroundColor: "var(--red)",
    };
  }
  return {
    backgroundColor,
  };
});
</script>
<script lang="ts">
export default {
  name: "x-text-image",
};
</script>

<style lang="scss" scoped>
.text-image {
  white-space: nowrap;
  .text-image-img {
    display: inline-flex;
    width: 24px;
    height: 24px;
    font-size: 12px;
    color: white;
    border-radius: $radius-small;
  }
}
</style>
