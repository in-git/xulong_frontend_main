<template>
  <div class="tag-form">
    <Draggable title="Form Edit" :h="560" :resizable="true" @close="showTagForm = false">
      <div class="form p-12">
        <div>
          <h1 class="text-bold text-24 mb-24">
            Edit
            <a-tag class="text-16">{{ tagForm.tagCode }}</a-tag>
          </h1>
          <a-form :model="tagForm" layout="vertical">
            <div>
              <a-row>
                <a-col :span="12">
                  <!-- Tag code -->
                  <a-form-item label="Tag Code" required>
                    <a-input
                      style="width: 300px"
                      disabled
                      v-model:value="tagForm.tagCode"
                    ></a-input>
                  </a-form-item>

                  <!-- Location -->
                  <a-form-item label="Location" required>
                    <a-input style="width: 300px" v-model:value="tagForm.location"></a-input>
                  </a-form-item>

                  <!-- Resolution -->
                  <a-form-item required style="width: 300px">
                    <template #label>
                      Tag resolution
                      <a-button type="link" @click="editResolution = !editResolution">
                        <EditFilled />
                      </a-button>
                    </template>
                    <a-card class="mt-12">
                      <a-descriptions v-if="!editResolution" layout="vertical">
                        <a-descriptions-item label="Inch">
                          <a-tag>{{ tagForm.resolutionDesc }}</a-tag>
                        </a-descriptions-item>
                        <a-descriptions-item label="Height">
                          <a-tag>{{ tagForm.resolutionHeight }}</a-tag>
                        </a-descriptions-item>
                        <a-descriptions-item label="Width">
                          <a-tag>{{ tagForm.resolutionWidth }}</a-tag>
                        </a-descriptions-item>
                      </a-descriptions>
                      <a-select
                        style="width: 160px"
                        v-model:value="tagForm.resolutionId"
                        v-else
                      ></a-select>
                    </a-card>
                  </a-form-item>
                </a-col>

                <!-- Station -->
                <a-col :span="12">
                  <!-- Color -->
                  <a-form-item label="Select tag color">
                    <DeviceColorPicker v-model="tagForm.tagColor"></DeviceColorPicker>
                  </a-form-item>
                  <a-flex justify="space-between">
                    <h3 class="text-bold">Station</h3>
                    <a-switch
                      v-model:checked="tagForm.bindMode"
                      checked-children="Auto"
                      checkedValue="1"
                      unCheckedValue="0"
                      un-checked-children="Manual"
                    ></a-switch>
                  </a-flex>

                  <a-divider class="my-8"></a-divider>

                  <a-form-item label="Select station" v-if="tagForm.bindMode === '0'">
                    <div class="devices">
                      <ul>
                        <li v-for="(item, key) in stations" :key="key">
                          <img :src="stationPng" width="32" />
                          <div class="text-bold">{{ item.stationName }}</div>
                          <div class="text-999 text-12">
                            {{ item.stationIp }}
                          </div>
                        </li>
                      </ul>
                    </div>
                  </a-form-item>
                  <div class="station-desc text-333" v-else>
                    Currently in automatic mode, the best base station will be selected
                  </div>
                </a-col>
              </a-row>
              <a-divider></a-divider>
              <div class="text-center">
                <a-button type="primary" htmlType="submit">
                  <template #icon>
                    <SaveOutlined />
                  </template>
                  Save
                </a-button>
              </div>
            </div>
          </a-form>
        </div>
      </div>
    </Draggable>
  </div>
</template>

<script setup lang="ts">
import { queryStation, type Station } from '@/api/modules/station/station';
import stationPng from '@/assets/station.png';
import Draggable from '@/components/draggable/Draggable.vue';
import DeviceColorPicker from '@/views/components/device-color-picker/DeviceColorPicker.vue';
import type { EditFilled, SaveOutlined } from '@ant-design/icons-vue';
import { showTagForm, tagForm } from './data';

const editResolution = ref(false);

const stations = ref<Station[]>([]);

const getStations = async () => {
  const { data } = await queryStation();
  if (data.data) {
    stations.value = data.data;
  }
  console.log(data.data);
};

onMounted(() => {
  getStations();
});
</script>

<style lang="scss" scoped>
@import './style';
</style>
