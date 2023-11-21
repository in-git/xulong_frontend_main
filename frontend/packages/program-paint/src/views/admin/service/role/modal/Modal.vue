<template>
  <div v-if="show" class="modal flex flex-col px-8">
    <div class="head flex justify-between align-center">
      <div class="text-16 text-bold py-8" style="font-size: 14px">角色分配</div>
      <div>
        <a-button size="mini" @click="close">
          <IconClose />
        </a-button>
      </div>
    </div>
    <div class="flex-1 flex gc-8 px-12">
      <div class="flex-1 roles flex flex-col gr-12 pt-8">
        <div v-for="(item, key) in treeList" :key="key" class="flex px-12 gc-6">
          <div class="module flex align-center">
            <label :for="item.key" class="flex gc-2 align-center">
              <a-tooltip :content="item.title">
                <div>{{ item.title }}</div>
              </a-tooltip>
              <input
                :id="item.key"
                v-model="item.selected"
                type="checkbox"
                @change="selectParent(item)"
              />
            </label>
          </div>
          <ul v-if="item.children" class="actions flex-1 gc-2">
            <li v-for="(m, n) in item.children" :key="n">
              <label :for="m.key" class="flex gc-2 align-center">
                <span>{{ m.title }}</span>
                <input
                  :id="m.key"
                  v-model="m.selected"
                  type="checkbox"
                  @change="selectChild(m)"
                />
              </label>
            </li>
          </ul>
        </div>
      </div>
      <div class="base-info">
        <a-card class="w-100" size="small" :bordered="false" title="基本信息">
          <a-form
            :model="formModal"
            auto-label-width
            :layout="'vertical'"
            size="small"
            @submit="save"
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
              <a-textarea v-model="formModal.remark" auto-size></a-textarea>
            </a-form-item>
            <!-- <a-form-item :label="t['状态']">
                  <a-radio-group v-model="formModal.status">
                    <a-radio value="0">{{ t["正常"] }}</a-radio>
                    <a-radio value="1">{{ t["禁用"] }}</a-radio>
                  </a-radio-group>
                </a-form-item> -->
            <a-form-item>
              <a-button html-type="submit" type="primary">
                {{ t['保存'] }}
              </a-button>
            </a-form-item>
          </a-form>
        </a-card>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
  import translate from '@/hook/useTranslate';
  import { ref, onMounted, computed } from 'vue';
  import { listMenu } from '@/api/service/system/menu';
  import { addRole, updateRole } from '@/api/service/user/roles';
  import { getResult } from '@/utils/form';
  import { formModal, resetForm, Tree, treeData } from '../form';

  const t = translate('角色管理');
  const tc = translate('公共模块');
  const td = translate('菜单');

  const emit = defineEmits(['update:show', 'refresh']);
  const props = defineProps<{
    show: boolean;
  }>();

  const selectParent = (item: Tree) => {
    const isExsit = formModal.value.menuIds.has(item.key);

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

      item.children.forEach((v) => {
        if (v.key === item.key) {
          v.selected = true;
        }
      });
    }
  };
  function buildTree(data: Array<any>, parentId = '0'): any[] {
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
    emit('update:show', !props.show);
  };
  const save = async (validate: any) => {
    if (!validate.errors) {
      formModal.value.menuIds = Array.from(formModal.value.menuIds) as any;

      let result;
      if (formModal.value.roleId) {
        result = await updateRole(formModal.value);
      } else {
        /* 新增 */
        result = await addRole(formModal.value);
      }
      getResult(result, null, formModal.value);
      resetForm();
      close();
      emit('refresh');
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
  @import './style.scss';
</style>
