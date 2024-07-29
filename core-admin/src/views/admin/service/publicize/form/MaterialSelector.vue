<template>
  <div class="flex">
    <a-row>
      <a-col :span="8">
        <a-form-item>
          <template #label>
            <div class="text-nowrap mr-8">图片</div>
          </template>
          <input v-model="data.url" />
          <a-button v-if="!data.url" @click="upload">上传</a-button>
          <template v-else>
            <a-image :src="data.url" width="60px"></a-image>
            <a-button type="outline" shape="circle" @click="data.url = ''">
              <IconClose />
            </a-button>
          </template>
        </a-form-item>
      </a-col>
      <a-col :span="8">
        <a-form-item>
          <template #label>
            <div class="text-nowrap mr-8">名称</div>
          </template>
          <a-input v-model="data.name" />
        </a-form-item>
      </a-col>
      <a-col :span="8">
        <a-form-item>
          <template #label>
            <div class="text-nowrap">时间</div>
          </template>
          <a-input-number v-model="data.second" />
        </a-form-item>
      </a-col>
    </a-row>
  </div>
</template>

<script setup lang="ts">
import { onMounted, ref } from "vue";

const emit = defineEmits(["upload"]);
type Data = {
  second: number;
  name: string;
  url: string;
};
const data = ref<Data>({
  second: 0,
  name: "",
  url: ""
});
const upload = () => {
  emit("upload");
};
const props = defineProps<{
  value: Data;
}>();

onMounted(() => {
  data.value = props.value;
});
</script>

<style lang="scss" scoped>
input {
  border: 1px solid #000;
  opacity: 0;
  position: absolute;
}
</style>
