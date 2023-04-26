<template>
  <div>
    <a-popover trigger="click" position="bottom" title="筛选">
      <a-button>
        <IconFilter />
      </a-button>
      <template #content>
        <a-row style="width: 260px;">
          <a-col :span="12"> 分辨率 </a-col>
          <a-col :span="12">
            <a-select style="width: 120px" :options="ratioList"></a-select>
          </a-col>
        </a-row>
      </template>
    </a-popover>
  </div>
</template>

<script setup lang="ts">
import { SelectOption } from "@arco-design/web-vue";

var props = defineProps<{
  ratioList: Array<SelectOption>;
}>();
</script>

<style lang="scss" scoped></style>
