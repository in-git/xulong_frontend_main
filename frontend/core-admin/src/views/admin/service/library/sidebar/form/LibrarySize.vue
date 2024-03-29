<template>
  <div class="library-size">
    <a-card :bordered="false">
      <a-form :model="librarySizeForm" :label-col-props="{ span: 5 }" @submit-success="submit">
        <a-form-item label="Name" field="name">
          <a-input v-model="librarySizeForm.sizeDesc"></a-input>
        </a-form-item>
        <a-form-item label="Width" field="width">
          <a-input-number v-model="librarySizeForm.width"></a-input-number>
        </a-form-item>
        <a-form-item label="Height" field="height">
          <a-input-number v-model="librarySizeForm.height"></a-input-number>
        </a-form-item>
        <a-row>
          <a-col :span="5" :offset="5">
            <a-button html-type="submit" type="primary">Save</a-button>
          </a-col>
        </a-row>
      </a-form>
    </a-card>
  </div>
</template>

<script setup lang="ts">
import { createLibrarySize } from "@/api/service/library/size";
import { LibrarySize } from "@/api/service/library/types";
import { Message } from "@arco-design/web-vue";
import { onMounted, ref } from "vue";
import { currentLibrarySize } from "../data";

const emit = defineEmits(["close"]);
const libraryObj: LibrarySize = {
  sizeId: "",
  sizeDesc: "",
  width: 0,
  height: 0,
  createTime: ""
};
const librarySizeForm = ref<LibrarySize>({
  ...libraryObj
});
const submit = async (e: any) => {
  if (!e.errors) {
    const { msg } = await createLibrarySize(librarySizeForm.value);
    Message.success(msg);
    emit("close");
  }
};

onMounted(() => {
  if (currentLibrarySize.value) {
    librarySizeForm.value = currentLibrarySize.value;
  }
});

const clear = () => {
  librarySizeForm.value = {
    ...libraryObj
  };
};

defineExpose({
  clear
});
</script>

<style lang="scss" scoped>
.library-size {
  width: 340px;
}
</style>
