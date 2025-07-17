<template>
  <a-modal title="新增多联屏组" width="700px" :footer="false" v-model:visible="visible">
    <a-card>
      <a-form :model="form" layout="vertical" ref="formRef" @submit-success="submit" :rules="rules">
        <a-form-item field="name" label="名称">
          <a-input allow-clear v-model="form.name"></a-input>
        </a-form-item>
        <a-form-item field="name" label="联屏数量">
          <a-input allow-clear v-model="form.name"></a-input>
        </a-form-item>
        <a-form-item field="name" help="素材要和联屏数量相同" label="选择联屏素材">
          <ul class="card-list" ref="listRef">
            <li v-for="(item, index) in fileList" :key="item.resId">
              <Resource :file="item" />
              <div class="close-icon" @click.stop="del(index)">
                <icon-close />
              </div>
              <a-badge :count="index + 1" class="index"></a-badge>
            </li>
            <li class="center cursor-pointer no-drag" @click="selectFile">
              <icon-plus />
            </li>
          </ul>
        </a-form-item>
        <a-row>
          <a-col>
            <div class="flex justify-center gap-2">
              <a-button type="primary" htmlType="submit">{{ tc["确定"] }}</a-button>
              <a-button @click="visible = false">{{ tc["取消"] }}</a-button>
            </div>
          </a-col>
        </a-row>
      </a-form>
      <FileSelector
        @change="onSelected"
        :limit="5"
        v-model:visible="displayFileSelector"
        multiple
      />
    </a-card>
  </a-modal>
</template>

<script setup lang="ts">
import { Library } from "@/api/service/library/types";
import { FieldRule } from "@arco-design/web-vue";
// @ts-ignore
import { moveArrayElement, useSortable } from "@vueuse/integrations/useSortable";
import FileSelector from "../../../components/file-selector/FileSelector.vue";

const listRef = useTemplateRef("listRef");

const visible = defineModel<boolean>();

const displayFileSelector = ref(false);

const tc = translate("公共模块");

const emit = defineEmits(["submit"]);

const formRef = ref();

const form = ref({
  name: "初始值"
});
const fileList = ref<Library[]>([]);
onMounted(() => {
  nextTick(() => {
    useSortable(listRef.value, fileList.value, {
      animation: 200,
      onUpdate: (e: any) => {
        moveArrayElement(fileList.value, e.oldIndex, e.newIndex, e);
      },
      filter: ".no-drag"
    });
  });
  reset();
});
const reset = () => {
  formRef.value?.resetFields();
};

const submit = () => {
  reset();

  visible.value = false;

  emit("submit");
};
const selectFile = () => {
  displayFileSelector.value = true;
};
const rules: Record<string, FieldRule[]> = {
  name: [{ required: true, message: "请输入名称" }]
};

const onSelected = (files: Library[]) => {
  fileList.value = [...files];
};

const del = (index: number) => {
  fileList.value?.splice(index, 1);
};
</script>

<style lang="scss" scoped>
.card-list {
  @apply grid grid-cols-4 w-full gap-2;
  li {
    border: 1px solid gray;
    position: relative;
    @apply h-[120px] w-full cursor-move;
  }
  .drag-hand {
    @apply h-[20px] w-[20px] absolute top-1 left-1 bg-gray-200 cursor-move  center select-none;
  }
  .close-icon {
    @apply right-0 top-0 absolute bg-red text-white w-[20px] h-[20px] center select-none cursor-pointer;
  }
  .index {
    @apply left-1 bottom-1 absolute;
  }
}
</style>
