<template>
  <div>
    <a-form :model="form" @submit-success="submit">
      <a-card class="mb-8">
        <div class="flex justify-between">
          <div>基础信息</div>
          <div>
            <a-button @click="showForm = false">
              <IconClose />
            </a-button>
          </div>
        </div>
      </a-card>
      <a-card class="mb-8">
        <a-steps changeable :current="step" @change="setCurrent">
          <a-step>基础信息</a-step>
          <a-step>设备选择</a-step>
          <a-step>时间选择</a-step>
        </a-steps>
      </a-card>

      <a-row v-if="step === 1">
        <a-col>
          <a-card>
            <a-form-item label="广告名称" field="name" required>
              <a-input v-model="form.name" style="width: 200px"></a-input>
            </a-form-item>
            <a-form-item label="广告区域">
              <a-card>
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
              </a-card>
            </a-form-item>
            <a-form-item label="广告素材">
              <a-card
                class="w-100"
                title="动态新增"
                :body-style="{ height: '400px', 'overflow-y': 'auto' }"
              >
                <MaterialSelector
                  v-for="(item, key) in form.materials"
                  :key="key"
                  :value="item"
                  @upload="upload(key)"
                  @del="delMaterial(item.id)"
                />
                <template #extra>
                  <a-button @click="addMaterial">新增</a-button>
                </template>
                <a-empty v-if="form.materials.length === 0" />
              </a-card>
            </a-form-item>
          </a-card>
        </a-col>
      </a-row>

      <a-row v-else-if="step === 2">
        <a-col :span="24">
          <a-card title="素材">
            <div>
              <a-radio-group
                v-model="form.type"
                type="button"
                class="mb-4"
                :options="objectsOptions"
              ></a-radio-group>
              <div>
                <a-card :body-style="{ height: '400px', 'overflow-y': 'auto' }">
                  <template v-if="form.type === '0'">
                    <DeviceSelector />
                  </template>
                  <template v-else-if="form.type === '1'">
                    <Group />
                  </template>
                  <template v-else> 全部设备 </template>
                </a-card>
              </div>
            </div>
          </a-card>
        </a-col>
      </a-row>

      <a-col v-else-if="step === 3" :span="24">
        <a-card title="时间" :body-style="{ height: '400px', 'overflow-y': 'auto' }">
          <TimeSelector
            v-for="(item, key) in form.publishTime"
            :key="key"
            :value="item"
            @del="delTime(item.id)"
          ></TimeSelector>
          <template #extra> <a-button @click="addTime">新增</a-button></template>
          <a-empty v-if="form.publishTime.length === 0" />
        </a-card>
        <div class="text-right mt-12">
          <a-button :loading="table.loading" type="primary" html-type="submit"> 保存 </a-button>
        </div>
      </a-col>
    </a-form>
    <FileSelector v-model:visible="visible" @change="selectFile"></FileSelector>
  </div>
</template>

<script setup lang="ts">
import { Library } from "@/api/service/library/types";
import { createPublicize, updatePublicize } from "@/api/service/publicize";
import { resp } from "@/utils/form";
import FileSelector from "@/views/admin/components/file-selector/FileSelector.vue";
import { nanoid } from "nanoid";
import { ref } from "vue";
import { list } from "../data/curd";
import { form, showForm } from "../data/form";
import { landscapeOptions, objectsOptions, portraitScreen } from "../data/options";
import { table } from "../data/table";
import DeviceSelector from "./DeviceSelector.vue";
import Group from "./Group.vue";
import MaterialSelector from "./MaterialSelector.vue";
import TimeSelector from "./TimeSelector.vue";

const step = ref(1);
const visible = ref();
const index = ref();
const upload = (key: number) => {
  visible.value = true;
  index.value = key;
};
const setCurrent = (current: number) => {
  step.value = current;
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
    work: [],
    id: nanoid()
  });
};

const addMaterial = () => {
  form.value.materials.push({
    name: "",
    second: 0,
    url: "",
    id: nanoid()
  });
};

const delMaterial = (id: string) => {
  form.value.materials = form.value.materials.filter((e) => e.id !== id);
};

const delTime = (id: string) => {
  form.value.publishTime = form.value.publishTime.filter((e) => e.id !== id);
};
</script>

<style lang="scss" scoped></style>
