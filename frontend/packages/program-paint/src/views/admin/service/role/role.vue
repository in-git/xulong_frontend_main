<template>
  <div>
    <div class="flex justify-between">
      <a-button type="primary" size="mini" @click="newItem">
        {{ t["新增"] }}
      </a-button>

      <InDelete @ok="delByIds" :disabled="selectedKeys.length <= 0" />
    </div>

    <a-divider></a-divider>

    <a-table
      v-bind="comTableConfig"
      page-position="bottom"
      :bordered="{ cell: true }"
      :columns="watchColumn"
      :data="tableData"
      :row-selection="rowSelection"
      @page-change="pageChange"
      row-key="roleId"
      :pagination="{
        pageSize: query.pageSize,
        total: query.total,
        current: query.pageNum,
        showJumper: true,
        showPageSize: true,
        showTotal: true,
      }"
    >
      <template #actions="{ record }">
        <div class="flex gc-4 justify-center">
          <a-button @click="editRole(record)" size="mini" shape="circle">
            <IconEdit />
          </a-button>
          <InDelete size="mini" shape="circle" @ok="delByIds(record.roleId)">
            <IconDelete />
          </InDelete>
        </div>
      </template>
    </a-table>

    <a-modal
      v-model:visible="formModal.show"
      title="操作"
      :footer="false"
      draggable
      width="800px"
    >
      <div class="flex gc-12">
        <a-row class="flex-1">
          <a-col>
            <a-card :title="t['路径选择']" size="small" :bordered="false">
              <template #extra>
                <a-switch v-model="checkStrictly" size="small">
                  父子联动
                </a-switch>
              </template>
              <a-scrollbar style="height: 400px; overflow: auto">
                <!--
   :field-names="{
                    key: 'id',
                    title: 'label',
                  }"
 check-strictly
                 -->
                <a-tree
                  v-model:checked-keys="formModal.menuIds"
                  :data="treeData"
                  multiple
                  checkable
                  v-model:half-checked-keys="treeSelectedKeys"
                  showLine
                  ref="tree"
                  :auto-expand-parent="true"
                  checked-strategy="all"
                  only-check-leaf
                  :check-strictly="checkStrictly"
                  default-expand-checked
                  default-expand-all
                />
              </a-scrollbar>
            </a-card>
          </a-col>
        </a-row>
        <a-row class="flex-1">
          <a-card title="基本信息" size="small" class="w-100" :bordered="false">
            <a-col>
              <a-form
                :model="formModal"
                @submit="save"
                size="mini"
                auto-label-width
              >
                <a-form-item :label="t['角色名称']">
                  <a-input v-model="formModal.roleName"></a-input>
                </a-form-item>
                <a-form-item :label="t['权限字符']">
                  <a-input v-model="formModal.roleKey"></a-input>
                </a-form-item>
                <a-form-item :label="t['排序']">
                  <a-input-number v-model="formModal.roleSort"></a-input-number>
                </a-form-item>
                <a-form-item :label="t['备注']">
                  <a-input v-model="formModal.remark"></a-input>
                </a-form-item>
                <!-- <a-form-item :label="t['状态']">
                  <a-radio-group v-model="formModal.status">
                    <a-radio value="0">{{ t["正常"] }}</a-radio>
                    <a-radio value="1">{{ t["禁用"] }}</a-radio>
                  </a-radio-group>
                </a-form-item> -->
                <a-form-item>
                  <a-button html-type="submit" type="primary">
                    {{ t["保存"] }}
                  </a-button>
                </a-form-item>
              </a-form>
            </a-col>
          </a-card>
        </a-row>
      </div>
    </a-modal>
  </div>
</template>

<script setup lang="ts">
import useTableConfig from "@/hook/useTableConfig";
import { getResult, resetForm } from "@/utils/form";
import { formModal } from "./form";
import { columns } from "./columns";
import { ref } from "vue";
import {
  addRole,
  delRole,
  listRole,
  updateRole,
} from "@/api/service/user/roles";
import InDelete from "../../components/InDelete.vue";
import { onMounted } from "vue";
import { listMenu, roleMenuTreeselect } from "@/api/service/system/menu";
import translate, { useTranslateTable } from "@/hook/useTranslate";
import { IQueryParams } from "@/interface/http/IAxios";
const { tableConfig, rowSelection, selectedKeys, comTableConfig } =
  useTableConfig(columns);
const watchColumn = useTranslateTable("角色管理", columns);

const query = ref<IQueryParams>({
  pageSize: 20,
  total: 0,
  pageNum: 1,
});
const checkStrictly = ref(false);
const treeSelectedKeys = ref<string[]>([]);
const t = translate("角色管理");
const treeData = ref();
const tableData = ref();
const tree = ref();
function buildTree(data: Array<any>, parentId = "0") {
  const result = [];
  for (const item of data) {
    if (item.parentId === parentId) {
      item.children = buildTree(data, item.menuId);
      if (item.children.length === 0) {
        delete item.children;
      }
      result.push({
        key: item.menuId,
        title: item.menuName,
        children: item.children,
      });
    }
  }
  return result;
}

const getMenuList = async () => {
  listMenu().then((res) => {
    const result = buildTree(res.data);
    treeData.value = result;
  });
  // const result = await getUserProfile();
  // treeData.value = result.data.menus;
};
/**
 * 注释: 新增一项
 *
 * */
const newItem = () => {
  resetForm(formModal.value);
  formModal.value.show = true;
};

const getList = () => {
  listRole().then((res: any) => {
    tableData.value = res.data;
    query.value.total = res.data.length;
  });
};
function pageChange(index: number) {
  tableConfig.value.current = index;
  getList();
}

async function delByIds(id: string) {
  const result = await delRole([id]);
  getResult(result, getList, formModal.value);
  selectedKeys.value = [];
}

onMounted(() => {
  getList();
  getMenuList();
});

const save = async () => {
  if (checkStrictly.value) {
    formModal.value.menuIds = treeSelectedKeys.value.concat(
      formModal.value.menuIds
    );
  }

  let result = undefined;
  if (formModal.value.roleId) {
    result = await updateRole(formModal.value);
  } else {
    /* 新增 */
    result = await addRole(formModal.value);
  }
  getResult(result, getList, formModal.value);
};

/**
 * 注释: 编辑角色
 *
 * */
const editRole = async (role: any) => {
  formModal.value = { ...role };
  formModal.value.menuIds = [];

  roleMenuTreeselect(role.roleId).then((res) => {
    const checkedKeys = res.data.checkedKeys;
    selectedKeys.value = res.data.checkedKeys;
    formModal.value.menuIds = checkedKeys.map((id: any) => `${id}`);
  });

  formModal.value.show = true;
};
</script>

<style lang="scss" scoped></style>
