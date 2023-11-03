<template>
  <div class="modal flex flex-col" v-if="show">
    <div class="head flex justify-between align-center">
      <div class="text-16 text-bold" style="font-size: 14px;">角色分配</div>
      <div>
        <a-button size="mini" @click="close">
          <IconClose />
        </a-button>
      </div>
    </div>
    <div class="flex-1 flex gc-8 px-12">
      <div class="flex-1 roles flex flex-col gr-4 pt-8">
        <div class="flex px-12 gc-6" v-for="(item, key) in treeList">
          <div class="module flex align-center">
            <label :for="item.key" class="flex gc-2 align-center">
              <span>{{ item.title }}</span>
              <input
                @change="selectParent(item)"
                type="checkbox"
                :id="item.key"
                v-model="item.selected"
              />
            </label>
          </div>
          <ul class="actions flex-1 gc-2" v-if="item.children">
            <li v-for="(m, n) in item.children">
              <label :for="m.key" class="flex gc-2 align-center">
                <span>{{ m.title }}</span>
                <input
                  type="checkbox"
                  :id="m.key"
                  v-model="m.selected"
                  @change="selectChild(m)"
                />
              </label>
            </li>
          </ul>
        </div>
      </div>
      <div class="base-info">
        <a-card class="w-100" :bordered="false" title="基本信息">
          <a-form
            :model="formModal"
            @submit="save"
            auto-label-width
            :layout="'vertical'"
          >
            <a-form-item
              :label="t['角色名称']"
              field="roleName"
              :rules="{
                required: true,
                minLength: 2,
                maxLength: 50,
                message: tc['校验失败'],
              }"
            >
              <a-input
                v-model="formModal.roleName"
                :placeholder="t['角色名称']"
                :max-length="50"
              ></a-input>
            </a-form-item>
            <a-form-item field="roleKey" :label="t['权限字符']" required>
              <a-input v-model="formModal.roleKey"></a-input>
            </a-form-item>
            <a-form-item field="roleSort" :label="t['排序']" required>
              <a-input-number v-model="formModal.roleSort"></a-input-number>
            </a-form-item>
            <a-form-item field="remark" :label="t['备注']">
              <a-textarea auto-size v-model="formModal.remark"></a-textarea>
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
        </a-card>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import translate from "@/hook/useTranslate";
import { formModal, Tree, treeData } from "../form";
import { ref } from "vue";
import { listMenu } from "@/api/service/system/menu";
import { onMounted } from "vue";
import { computed } from "vue";
import { addRole, updateRole } from "@/api/service/user/roles";
import { getResult } from "@/utils/form";

const t = translate("角色管理");
const tc = translate("公共模块");
const td = translate("菜单");

const emit = defineEmits(["update:show",'refresh']);
const props = defineProps<{
  show: boolean;
}>();

const selectParent = (item: Tree) => {
  const isExsit = formModal.value.menuIds.has(item.key);
  console.log(item.key);

  if (!isExsit) {
    formModal.value.menuIds.add(item.key);
    if (item.children) {
      item.children.forEach((m) => {
        formModal.value.menuIds.add(m.key);
        m.selected = true;
      });
    }
  } else {
    formModal.value.menuIds.delete(item.key);
    if (item.children) {
      item.children.forEach((m) => {
        formModal.value.menuIds.delete(m.key);
        m.selected = false;
      });
    }
  }
  console.log(formModal.value.menuIds);
};
const selectChild = (item: Tree) => {
  const isExsit = formModal.value.menuIds.has(item.key);
  if (isExsit) {
    formModal.value.menuIds.delete(item.key);
    item.children.forEach((v) => {
      if (v.key === item.key) {
        v.selected = false;
      }
    });
  } else {
    formModal.value.menuIds.add(item.key);
    console.log(item);

    item.children.forEach((v) => {
      if (v.key === item.key) {
        v.selected = true;
      }
    });
  }
};
function buildTree(data: Array<any>, parentId = "0"): any[] {
  const result = [];
  for (const item of data) {
    if (item.parentId === parentId) {
      item.children = buildTree(data, item.menuId);
      if (item.children.length === 0) {
        delete item.children;
      }
      result.push({
        key: item.menuId,
        title: td.value[item.menuName],
        children: item.children || [],
        selected: false,
      });
    }
  }
  return result;
}
const getMenuList = async () => {
  const { data } = await listMenu();
  treeData.value = buildTree(data);
};

const close = () => {
  emit("update:show", !props.show);
};
const save = async (validate: any) => {

  if (!validate.errors) {
    formModal.value.menuIds = Array.from(formModal.value.menuIds) as any;

    let result = undefined;
    if (formModal.value.roleId) {
      result = await updateRole(formModal.value);
    } else {
      /* 新增 */
      result = await addRole(formModal.value);
    }
    getResult(result, null, formModal.value);
    close();
    emit('refresh')
  }
};

onMounted(() => {
  getMenuList();
});

const treeList = computed(() => {
  return treeData.value;
});
</script>

<style lang="scss" scoped>
@import "./style.scss";
</style>
