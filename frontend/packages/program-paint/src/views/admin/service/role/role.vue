<template>
  <div>
    <div class="flex justify-between">
      <a-button type="primary" size="mini" @click="newItem">
        {{ t['新增'] }}
      </a-button>
    </div>

    <a-divider></a-divider>

    <a-table
      v-bind="comTableConfig"
      page-position="bottom"
      :bordered="{ cell: true }"
      :columns="watchColumn"
      :data="tableData"
      :row-selection="rowSelection"
      row-key="roleId"
      :pagination="{
        pageSize: query.pageSize,
        total: query.total,
        current: query.pageNum,
        showJumper: true,
        showPageSize: true,
        showTotal: true,
      }"
      @page-change="pageChange"
    >
      <template #actions="{ record }">
        <div class="flex gc-4 justify-center">
          <a-button size="mini" shape="circle" @click="editRole(record)">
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
      :title="tc['操作']"
      :footer="false"
      draggable
      width="800px"
    >
      <div class="flex gc-12">
        <a-row class="flex-1">
          <a-col>
            <a-card :title="t['路径选择']" size="small" :bordered="false">
              <!-- <template #extra>
                <div>
                  <span class="text-12" v-if="!checkStrictly">全选</span>
                  <span class="text-12" v-else>半选</span>
                  <a-switch size="small" v-model="checkStrictly"></a-switch>
                </div>
              </template> -->
              <a-scrollbar style="height: 400px; overflow: auto">
                <a-tree
                  ref="tree"
                  v-model:checked-keys="formModal.menuIds"
                  v-model:half-checked-keys="treeSelectedKeys"
                  :data="treeData"
                  multiple
                  :check-strictly="checkStrictly"
                  checkable
                  show-line
                  :auto-expand-parent="true"
                  checked-strategy="all"
                  only-check-leaf
                  default-expand-checked
                  default-expand-all
                />
              </a-scrollbar>
            </a-card>
          </a-col>
        </a-row>
        <a-row class="flex-1">
          <a-card size="small" class="w-100" :bordered="false">
            <a-col>
              <a-form
                :model="formModal"
                size="mini"
                auto-label-width
                @submit="save"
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
                    {{ t['保存'] }}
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
  import useTableConfig from '@/hook/useTableConfig';
  import { getResult, resetForm } from '@/utils/form';
  import { ref, onMounted } from 'vue';
  import {
    addRole,
    delRole,
    listRole,
    updateRole,
  } from '@/api/service/user/roles';
  import { listMenu, roleMenuTreeselect } from '@/api/service/system/menu';
  import translate, { useTranslateTable } from '@/hook/useTranslate';
  import { IQueryParams } from '@/interface/http/IAxios';
  import { useArrayUnique } from '@vueuse/core';
  import InDelete from '../../components/InDelete.vue';
  import { columns } from './columns';
  import { formModal } from './form';

  const { tableConfig, rowSelection, selectedKeys, comTableConfig } =
    useTableConfig(columns);
  const watchColumn = useTranslateTable('角色管理', columns);
  const td = translate('菜单');
  const checkStrictly = ref(true);
  const query = ref<IQueryParams>({
    pageSize: 20,
    total: 0,
    pageNum: 1,
    orderByColumn: 'create_time',
    isAsc: 'desc',
  });
  const treeSelectedKeys = ref<string[]>([]);
  const t = translate('角色管理');

  const tc = translate('公共模块');
  const treeData = ref();
  const tableData = ref();
  const tree = ref();
  function buildTree(data: Array<any>, parentId = '0') {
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
          children: item.children,
        });
      }
    }
    return result;
  }
  // const onChange = ()=>{
  //   if(checkStrictly.value){
  //     formModal.value.menuIds = useArrayUnique(treeSelectedKeys.value.concat(
  //       formModal.value.menuIds
  //     )).value
  //   }else{
  //     formModal.value.menuIds=formModal.value.menuIds.filter(item=>{
  //       return !treeSelectedKeys.value.includes(item)
  //     })
  //   }

  // }
  const getMenuList = async () => {
    listMenu().then((res) => {
      treeData.value = buildTree(res.data);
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
    listRole(query.value).then((res: any) => {
      tableData.value = res.data.map((e: any) => {
        if (e.i18n) {
          e.roleName = t.value[e.roleName];
        }
        return e;
      });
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
      formModal.value.menuIds = useArrayUnique(
        treeSelectedKeys.value.concat(formModal.value.menuIds)
      ).value;
    }

    let result;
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
      const { checkedKeys } = res.data;
      selectedKeys.value = res.data.checkedKeys;
      formModal.value.menuIds = checkedKeys.map((id: any) => `${id}`);
    });

    formModal.value.show = true;
  };
</script>

<style lang="scss" scoped></style>
