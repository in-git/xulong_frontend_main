<template>

</template>

<script setup lang="ts">
import { Tag } from "@/api/service/priceTag/types";
import { ref } from "vue";
const showSelf = ref(false);
const props = defineProps<{
  tag: Partial<Tag>;
}>();
</script>

<style lang="scss" scoped>
.x-dispatch {
  width: 80%;
  height: 80%;
}
</style>
