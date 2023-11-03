<template>
  <div class="flex flex-nowrap">
    <a-dropdown :popup-max-height="false">
      <a-button size="mini">{{ t['硬件'] }} <icon-down /></a-button>
      <template #content>
        <a-doption
          :disabled="selectedKeys.length == 0"
          @click="hardwareModel = true"
          >{{ t['升级固件'] }}
        </a-doption>
        <a-doption
          :disabled="selectedKeys.length == 0"
          @click="flashModal = true"
          >{{ t['闪灯'] }}
        </a-doption>
        <a-doption v-auth="userInfo" @click="upgradeHardware">
          {{ t['上传固件'] }}</a-doption
        >
      </template>
    </a-dropdown>
    <a-modal v-model:visible="hardwareModel" :title="t['操作']" :footer="false">
      <a-space direction="vertical" fill>
        <a-select
          v-model="upgrade.resolution"
          size="mini"
          :options="ratioList"
          :placeholder="t['价签尺寸']"
          @change="getVersionList"
        >
        </a-select>
        <div>
          <a-select
            v-model="upgrade.version"
            size="mini"
            :options="upgrade.versionList"
            :placeholder="t['固件版本']"
            @change="() => {}"
          >
          </a-select>
        </div>
        <div class="flex justify-between">
          <a-button type="primary" long size="mini" @click="oneKeyUpgrade">
            {{ t['升级'] }}
          </a-button>
        </div>
      </a-space>
    </a-modal>
    <a-modal
      v-model:visible="flashModal"
      draggable
      :title="t['操作']"
      :footer="false"
    >
      <a-row>
        <a-col>
          <a-space direction="vertical" fill>
            <div>{{ t['次数'] }}</div>
            <a-input-number
              v-model="lightConfig.times"
              :placeholder="t['次数']"
            ></a-input-number>
            <div>
              <div>{{ t['颜色'] }}</div>
              <a-select
                v-model="lightConfig.color"
                :options="lightColor"
                :placeholder="t['颜色']"
                :field-names="{ label: 'title' }"
              ></a-select>
            </div>

            <div>
              <a-button size="mini" type="primary" @click="sendLight">
                {{ t['确定'] }}
              </a-button>
            </div>
          </a-space>
        </a-col>
      </a-row>
    </a-modal>
  </div>
</template>

<script setup lang="ts">
  import {
    light,
    listFw,
    upgradeVersion,
  } from '@/api/service/priceTag/priceTag';
  import { updateFile } from '@/api/service/utils';
  import { lightColor } from '@/data/system/selection';
  import translate from '@/hook/useTranslate';
  import { getUserInfo } from '@/store/modules/user/utils';
  import { useUploadFile } from '@/utils/file';
  import { getResult } from '@/utils/form';
  import { SelectOption } from '@arco-design/web-vue';
  import { ref } from 'vue';

  const t = translate('价签管理');
  const userInfo = getUserInfo();
  const lightConfig = ref({
    times: 1,
    color: '1',
  });
  const hardwareModel = ref(false);
  const flashModal = ref(false);
  const upgrade = ref({
    versionList: [],
    resolution: '',
    version: '',
  });
  const props = defineProps<{
    selectedKeys: string[];
    ratioList: Array<SelectOption>;
  }>();

  /**
   * 注释: 升级固件
   *
   * */
  const upgradeHardware = async () => {
    const file = await useUploadFile('.bin');
    const res = await updateFile(file, '/firmware/firmware/upload');
    getResult(res.data, null, null);
  };

  /**
   * 注释: 获取版本列表
   *
   * */
  const getVersionList = () => {
    listFw(upgrade.value.resolution)
      .then((res) => {
        upgrade.value.versionList = res.data;
      })
      .catch((err) => {
        // err
      });
  };

  const oneKeyUpgrade = () => {
    upgradeVersion({
      firmware: {
        resolutionId: upgrade.value.resolution,
        version: upgrade.value.version,
      },
      tags: props.selectedKeys,
    }).then((res) => {
      getResult(res, null, null);
    });
  };

  /**
   * 注释: 闪灯
   *
   * */
  const sendLight = () => {
    light({
      ...lightConfig.value,
      tags: [...props.selectedKeys],
    }).then((res) => {
      getResult(res, null, null);
      flashModal.value = false;
    });
  };
</script>
