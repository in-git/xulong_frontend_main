<template>
  <div>
    <a-row :gutter="12">
      <a-col :span="6">
        <a-form-item>
          <template #label>
            <div class="text-nowrap mr-8">图片</div>
          </template>
          <input v-model="data.url" />
          <a-button v-if="!data.url" @click="upload">上传</a-button>
          <template v-else>
            <div class="image relative">
              <img :src="data.url" width="60px" />
              <div class="absolute close">
                <IconClose @click="data.url = ''" />
              </div>
            </div>
          </template>
        </a-form-item>
      </a-col>
      <a-col :span="7">
        <a-form-item>
          <template #label>
            <div class="text-nowrap mr-8">名称</div>
          </template>
          <a-input v-model="data.name" />
        </a-form-item>
      </a-col>
      <a-col :span="7">
        <a-form-item>
          <template #label>
            <div class="text-nowrap">时间</div>
          </template>
          <a-input-number v-model="data.second" />
        </a-form-item>
      </a-col>
      <a-col :span="3">
        <a-button @click="del">
          <IconDelete />
        </a-button>
      </a-col>
    </a-row>
  </div>
</template>

<script setup lang="ts">
import { onMounted, ref } from "vue";

const emit = defineEmits(["upload", "del"]);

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
const del = () => {
  emit("del");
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
.close {
  position: absolute;
  top: 0;
  right: 0;
}
</style>
