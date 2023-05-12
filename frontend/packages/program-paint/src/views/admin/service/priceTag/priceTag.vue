<template>
  <div class="p-16">
    <div class="flex justify-between">
      <div class="flex gc-4">
        <a-button type="primary" @click="openModal">{{ t["新增"] }}</a-button>
        <!-- 升级 -->
        <a-button :disabled="selectedKeys.length === 0" @click="bindAndSend"
          >{{ t["绑定下发"] }}
        </a-button>
        <Upgrade :selected-keys="selectedKeys" :ratio-list="ratioList" />
      </div>
      <div class="flex align-center">
        <a-button @click="getList">
          <IconRefresh />
        </a-button>
        <a-input-search
          @search="getList"
          search-button
          v-model="query.tagCode"
          @keydown.enter="getList"
        ></a-input-search>
        <!-- 过滤 -->
        <tag-filter
          :ratio-list="ratioList"
          v-model:query="query"
          @ok="getList"
        />
      </div>
      <div>
        <InDelete @ok="delByIds" :disabled="selectedKeys.length <= 0" />
      </div>
    </div>
    <a-divider></a-divider>
    <a-table
      v-bind="comTableConfig"
      :scroll="{ x: '160%', y: '720px' }"
      :bordered="{ cell: true }"
      :columns="watchColumn"
      :data="tableData"
      :row-selection="rowSelection"
      v-model:selectedKeys="selectedKeys"
      @page-change="pageChange"
      :loading="loading"
      row-key="tagId"
      :pagination="{
        pageSize: query.pageSize,
        total: query.total,
        current: query.pageNum,
      }"
    >
      <template #imgSrc="{ record }">
        <a-image
          v-if="record.imgSrc"
          :src="record.imgSrc"
          width="100"
          height="45"
        ></a-image>
      </template>
      <template #rssi="{ record }">
        <a-progress
          :percent="record.rssi / 100"
          size="small"
          type="circle"
        ></a-progress>
      </template>
      <template #soc="{ record }">
        <a-progress
          :percent="record.soc / 100"
          size="small"
          type="circle"
        ></a-progress>
      </template>
      <template #tagCode="{ record }">
        <a-typography-paragraph copyable>
          {{ record.tagCode }}
        </a-typography-paragraph>
      </template>
      <template #bindMode="{ record }">
        <a-tag>{{ getBindMode(record.bindMode) }}</a-tag>
      </template>
      <!-- 状态 -->
      <template #status="{ record }">
        <a-tag :color="record.status === '1' ? 'red' : 'green'">
          {{ isOnline(record.status) }}
        </a-tag>
      </template>
      <template #optional="{ record }">
        <div class="flex gc-4">
          <a-button size="mini" @click="openFormModal(record)" shape="circle">
            <IconEdit />
          </a-button>
          <a-popconfirm
            :content="t['执行操作']"
            @ok="delByIds(record.tagId)"
            :ok-text="t['确定']"
            :cancle-text="t['取消']"
          >
            <a-button status="danger" size="mini" shape="circle">
              <IconDelete />
            </a-button>
          </a-popconfirm>
        </div>
      </template>
      <template #footer>
        <div class="flex gc-12">
          <div>
            <span>{{ t["总计"] }}</span>
            <span>
              <a-tag>{{ query.total }}</a-tag>
            </span>
          </div>
          <div>
            <span>{{ t["已选中"] }}</span>
            <a-tag>{{ selectedKeys.length }}</a-tag>
          </div>
          <div>
            <a-button size="mini" @click="selectedKeys = []">
              <IconRefresh />
            </a-button>
          </div>
        </div>
      </template>
    </a-table>

    <!-- 模态框 -->
    <a-modal
      v-model:visible="form.modal"
      :draggable="true"
      :title="tc['操作']"
      :footer="false"
      :mask-closable="false"
    >
      <a-form :model="form" layout="vertical" @submit="updateTag">
        <a-form-item
          field="tagCode"
          :rules="{ required: true, length: 18, message: tc['校验失败'] }"
          :label="t['价签编码']"
        >
          <a-input
            allow-clear
            :max-length="18"
            show-word-limit
            v-model="form.tagCode"
          />
        </a-form-item>
        <!--  -->
        <a-form-item
          field="tagResolution"
          :rules="{ required: true, message: tc['校验失败'] }"
          :label="t['价签分辨率']"
        >
          <a-select
            :options="ratioList"
            v-model="form.tagResolution"
          ></a-select>
        </a-form-item>
        <!--  -->
        <a-form-item
          field="tagColor"
          :rules="{ required: true, message: tc['校验失败'] }"
          :label="t['价签颜色']"
        >
          <a-select
            :options="deviceColorList"
            v-model="form.tagColor"
            :field-names="{ label: 'title' }"
          ></a-select>
        </a-form-item>
        <a-form-item
          field="stationId"
          :rules="{ required: true, message: tc['校验失败'] }"
          :label="t['选取基站']"
        >
          <a-select :options="stationList" v-model="form.stationId"></a-select>
        </a-form-item>

        <!-- <a-form-item field="mac" :label="t['mac']">
          <a-auto-complete v-model="form.mac" :data="macData" />
        </a-form-item> -->
        <a-form-item field="bindMode" :label="t['绑定模式']">
          <a-radio-group v-model="form.bindMode">
            <a-radio :value="'1'">{{ t["手动"] }}</a-radio>
            <a-radio :value="'0'">{{ t["自动"] }}</a-radio>
          </a-radio-group>
        </a-form-item>
        <a-form-item>
          <a-button html-type="submit" type="primary">{{ t["保存"] }}</a-button>
        </a-form-item>
      </a-form>
    </a-modal>
  </div>
</template>

<script setup lang="ts">
import useTableConfig from "@/hook/useTableConfig";
import { onMounted, ref } from "vue";
import InDelete from "../../components/InDelete.vue";
import { columns, form, resetForm } from "./form";
import { Tag } from "@/api/service/priceTag/types";
import {
  listPriceTag,
  delPriceTag,
  updatePriceTag,
  addPriceTag,
} from "@/api/service/priceTag/priceTag";
import { Message, SelectOption } from "@arco-design/web-vue";
import translate, { useTranslateTable } from "@/hook/useTranslate";
import { listResolution } from "@/api/service/device/device";
import { listStation } from "@/api/service/station/station";
import { getResult } from "@/utils/form";
import { deviceColorList } from "@/data/system/selection";
import { getBindMode, isOnline } from "@/data/system/status";
import TagFilter from "./tag-filter.vue";
import Upgrade from "./upgrade.vue";
import { useRouter } from "vue-router";
import { currentNavigation } from "@/data/bus/system";

const router = useRouter();
const t = translate("价签管理");
const tc = translate("公共模块");
const { rowSelection, selectedKeys, comTableConfig, loading } =
  useTableConfig(columns);
const tableData = ref([] as Array<Tag>);
const watchColumn = useTranslateTable("价签管理", columns);
const ratioList = ref<Array<SelectOption>>([]);
const stationList = ref<Array<SelectOption>>([]);
const query = ref({
  tagCode: "",
  tagResolution: "",
  status: "",
  pageNum: 1,
  pageSize: 10,
  total: 0,
});

/**
 * todo:
 *
 * */
const bindAndSend = () => {
  currentNavigation.value.params = selectedKeys.value;
  currentNavigation.value.component = "device/device/index";
  router.push({
    path: "/home/",
    query: {
      module: currentNavigation.value.component.split("/")[1],
    },
  });
};

/* 价签尺寸列表 */
listResolution().then((res) => {
  ratioList.value = res.rows.map((item) => {
    return {
      label: item.description,
      value: item.resolutionId,
    };
  });
});
listStation().then((res) => {
  stationList.value = res.rows.map((item) => {
    return {
      label: item.stationName,
      value: item.stationId,
    };
  });
});
/* 获取价签列表 */
function getList() {
  loading.value = true;
  // selectedKeys.value = [];
  listPriceTag(query.value).then((res) => {
    tableData.value = res.rows;
    query.value.total = res.total;
    loading.value = false;
  });
}

onMounted(() => {
  getList();
});
function pageChange(index: number) {
  query.value.pageNum = index;
  getList();
}

function openFormModal(tag: Tag) {
  form.value = { ...tag, modal: true };
}

async function delByIds(id: string) {
  let ids = [];
  if (id) {
    ids = [id];
  } else {
    ids = selectedKeys.value;
  }
  const result = await delPriceTag(ids);
  if (result.code === 200) {
    Message.success(result.msg);
    getList();
  }
}
/**
 * todo:
 *
 * */
const updateTag = async () => {
  if (form.value.tagId) {
    const res = await updatePriceTag(form.value);
    getResult(res, getList, form.value);
  } else {
    const res = await addPriceTag(form.value);
    getResult(res, getList, form.value);
  }
};
/* 打开模态框 */
const openModal = () => {
  resetForm();
  form.value.modal = true;
};
</script>
