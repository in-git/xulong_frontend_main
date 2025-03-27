<template>
  <div class="flex flex-nowrap">
    <HardwareUpdate :selected-keys="selectedKeys" />

    <a-button :disabled="selectedKeys.length == 0" @click="flashModal = true">
      {{ t["闪灯"] }}
    </a-button>

    <a-modal v-model:visible="flashModal" draggable :title="t['操作']" :footer="false">
      <a-row>
        <a-col>
          <a-space direction="vertical" fill>
            <div>{{ t["次数"] }}</div>
            <a-input-number v-model="lightConfig.times" :placeholder="t['次数']"></a-input-number>
            <div>
              <div>{{ t["颜色"] }}</div>
              <a-select
                v-model="lightConfig.color"
                :options="lightColor"
                :placeholder="t['颜色']"
              ></a-select>
            </div>

            <div>
              <a-button type="primary" @click="sendLight">
                {{ t["确定"] }}
              </a-button>
            </div>
          </a-space>
        </a-col>
      </a-row>
    </a-modal>
  </div>
</template>

<script setup lang="ts">
import { queryModel } from "@/api/service/model/model";
import { light } from "@/api/service/priceTag/priceTag";
import HardwareUpdate from "@/components/common/HardwareUpdate.vue";
import { lightColor } from "@/data/system/selection";

const t = translate("价签管理");
const lightConfig = ref({
  times: 1,
  color: "1"
});

const ratioList = ref<any[]>([]);
const flashModal = ref(false);

const getModelList = async () => {
  if (ratioList.value.length === 0) {
    const res = await queryModel();
    ratioList.value = res.data.map((e: any) => {
      return {
        label: e.description,
        value: e.id
      };
    });
  }
};

const props = defineProps<{
  selectedKeys: string[];
}>();

onMounted(() => {
  getModelList();
});

/**
 * 注释: 闪灯
 *
 * */
const sendLight = () => {
  light({
    ...lightConfig.value,
    tags: [...props.selectedKeys]
  });
};
</script>
