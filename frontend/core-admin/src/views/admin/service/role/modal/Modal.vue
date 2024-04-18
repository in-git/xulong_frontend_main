<template>
  <div class="modal">
    <a-card :bordered="false">
      <a-form :model="formModal" auto-label-width :layout="'vertical'" @submit-success="save">
        <a-form-item field="roleKey" :label="t['权限字符']">
          <a-input v-model="formModal.roleKey"></a-input>
        </a-form-item>
        <a-form-item field="roleSort" :label="t['排序']" required> div </a-form-item>
        <a-form-item field="remark" :label="t['备注']">
          <a-textarea v-model="formModal.remark" auto-size></a-textarea>
        </a-form-item>
        <a-form-item :label="t['角色名称']">
          <div>
            <div>
              <a-checkbox v-model="checkStrictly">父子关联</a-checkbox>
            </div>
            <a-card class="tree">
              <a-tree
                v-model:expanded-keys="expandedKeys"
                v-model:checked-keys="formModal.menuIds"
                v-model:half-checked-keys="halfCheckedKeys"
                block-node
                :data="treeData"
                :check-strictly="!checkStrictly"
                checkable
                checked-strategy="all"
              ></a-tree>
            </a-card>
          </div>
        </a-form-item>
        <a-form-item :label="t['状态']">
          <a-radio-group v-model="formModal.status">
            <a-radio value="0">{{ t["正常"] }}</a-radio>
            <a-radio value="1">{{ t["禁用"] }}</a-radio>
          </a-radio-group>
        </a-form-item>
        <a-form-item>
          <a-button html-type="submit" type="primary">
            {{ t["保存"] }}
          </a-button>
        </a-form-item>
      </a-form>
    </a-card>
  </div>
</template>

<script setup lang="ts">
import { listMenu } from "@/api/service/system/menu";
import { addRole, updateRole } from "@/api/service/user/roles";
import translate from "@/hook/useTranslate";
import { getResult } from "@/utils/form";
import { onMounted, ref } from "vue";
import { formModal, resetForm, treeData } from "../form";

const t = translate("角色管理");
const tc = translate("公共模块");
const td = translate("菜单");
const checkStrictly = ref(false);
const expandedKeys = ref<[]>([]);

const halfCheckedKeys = ref([]);
const emit = defineEmits(["update:show", "refresh"]);

function buildTree(data: Array<any>, parentId = "0"): any[] {
  const result = [];
  // eslint-disable-next-line no-restricted-syntax
  for (const item of data) {
    if (item.parentId === parentId) {
      item.children = buildTree(data, item.menuId);
      if (item.children.length === 0) {
        delete item.children;
      }
      result.push({
        key: item.menuId,
        title: td.value[item.menuName] || item.menuName,
        children: item.children || [],
        selected: false
      });
    }
  }
  return result;
}
const getMenuList = async () => {
  const { data } = await listMenu();
  treeData.value = buildTree(data);
};

const save = async (validate: any) => {
  if (!validate.errors) {
    formModal.value.menuIds = Array.from(formModal.value.menuIds) as any;
    let result;
    formModal.value.menuIds = formModal.value.menuIds.concat(halfCheckedKeys.value);
    if (formModal.value.roleId) {
      result = await updateRole(formModal.value);
    } else {
      /* 新增 */
      result = await addRole(formModal.value);
    }

    getResult(result, null, formModal.value);
    resetForm();
    emit("refresh");
  }
};

onMounted(() => {
  getMenuList();
});
</script>

<style lang="scss" scoped>
@import "./style.scss";
</style>
