<template>
  <div>
    <a-form :model="form" @submit-success="submit">
      <a-card title="基础信息">
        <template #extra>
          <a-button :loading="table.loading" type="primary" html-type="submit"> 确定 </a-button>
        </template>
        <a-row>
          <a-col :span="12">
            <a-form-item label="广告名称" field="name" required>
              <a-input v-model="form.name"></a-input>
            </a-form-item>
            <a-form-item label="广告区域">
              <div class="flex">
                <div class="text-nowrap">横屏</div>
                <a-radio-group v-model="form.publicizeSize" :options="landscapeOptions">
                </a-radio-group>
              </div>
              <div class="flex">
                <div class="text-nowrap">竖屏</div>
                <a-radio-group v-model="form.publicizeSize" :options="portraitScreen">
                </a-radio-group>
              </div>
            </a-form-item>
            <a-form-item label="广告素材">
              <a-card class="w-100">
                <MaterialSelector
                  v-for="(item, key) in form.materials"
                  :key="key"
                  :value="item"
                  @upload="upload(key)"
                />
                <a-button @click="addMaterial">新增</a-button>
              </a-card>
            </a-form-item>
          </a-col>
          <a-col :span="12">
            <a-form-item label="广告对象">
              <div>
                <a-radio-group
                  v-model="form.type"
                  type="button"
                  :options="objectsOptions"
                ></a-radio-group>
                <div>
                  <a-card>
                    <template v-if="form.type === '0'">
                      <DeviceSelector class="mt-8" />
                    </template>
                    <template v-else-if="form.type === '1'">
                      <Group />
                    </template>
                    <template v-else> 全部设备 </template>
                  </a-card>
                </div>
              </div>
            </a-form-item>
            <a-form-item label="时间选择">
              <a-card class="w-100">
                <TimeSelector
                  v-for="(item, key) in form.publishTime"
                  :key="key"
                  :value="item"
                ></TimeSelector>
                <a-button @click="addTime">新增</a-button>
              </a-card>
            </a-form-item>
          </a-col>
        </a-row>
      </a-card>
    </a-form>
    <FileSelector v-model:visible="visible" @change="selectFile"></FileSelector>
  </div>
</template>

<script setup lang="ts">
import { Library } from "@/api/service/library/types";
import { createPublicize, updatePublicize } from "@/api/service/publicize";
import { resp } from "@/utils/form";
import FileSelector from "@/views/admin/components/file-selector/FileSelector.vue";
import { ref } from "vue";
import { list } from "../data/curd";
import { form, showForm } from "../data/form";
import { landscapeOptions, objectsOptions, portraitScreen } from "../data/options";
import { table } from "../data/table";
import DeviceSelector from "./DeviceSelector.vue";
import Group from "./Group.vue";
import MaterialSelector from "./MaterialSelector.vue";
import TimeSelector from "./TimeSelector.vue";

const visible = ref();
const index = ref();
const upload = (key: number) => {
  visible.value = true;
  index.value = key;
};

const selectFile = (files: Library[]) => {
  // eslint-disable-next-line prefer-destructuring
  form.value.materials[index.value].url = files[0].uri;
};

const submit = async () => {
  table.value.loading = true;
  if (form.value.id) {
    await resp(updatePublicize, form.value);
  } else {
    await resp(createPublicize, form.value);
  }
  table.value.loading = false;
  list();
  showForm.value = false;
};

const addTime = () => {
  form.value.publishTime.push({
    type: "",
    start: "",
    end: "",
    work: []
  });
};

const addMaterial = () => {
  form.value.materials.push({
    name: "",
    second: 0,
    url: ""
  });
};
</script>

<style lang="scss" scoped></style>
