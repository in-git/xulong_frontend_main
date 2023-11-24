<template>
  <div>
    <a-card :bordered="false" class="mb-12">
      <div class="flex justify-between">
        <a-button type="primary" @click="newItem">
          {{ t['新增'] }}
        </a-button>
      </div>
    </a-card>

    <a-card :bordered="false">
      <a-table
        v-bind="comTableConfig"
        page-position="bottom"
        :columns="watchColumn"
        :data="tableData"
        :row-selection="rowSelection"
        row-key="roleId"
        size="medium"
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
            <a-button shape="circle" @click="editRole(record)">
              <IconEdit />
            </a-button>
            <InDelete shape="circle" @ok="delByIds(record.roleId)">
              <IconDelete />
            </InDelete>
          </div>
        </template>
      </a-table>
    </a-card>

    <Modal v-model:show="showModal" @refresh="getList"></Modal>
  </div>
</template>

<script setup lang="ts">
  import useTableConfig from '@/hook/useTableConfig';
  import { getResult } from '@/utils/form';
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
  import InDelete from '../../components/InDelete.vue';
  import { columns } from './columns';
  import { formModal, resetForm, treeData } from './form';
  import Modal from './modal/Modal.vue';

  const showModal = ref(false);
  const { tableConfig, rowSelection, selectedKeys, comTableConfig } =
    useTableConfig(columns);
  const watchColumn = useTranslateTable('角色管理', columns);
  const query = ref<IQueryParams>({
    pageSize: 20,
    total: 0,
    pageNum: 1,
    orderByColumn: 'create_time',
    isAsc: 'desc',
  });
  const t = translate('角色管理');

  const tableData = ref();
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
  /**
   * 注释: 新增一项
   *
   * */
  const newItem = () => {
    resetForm();
    showModal.value = true;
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
  });

  /**
   * 注释: 编辑角色
   *
   * */
  const editRole = async (role: any) => {
    formModal.value = { ...role };
    formModal.value.menuIds = new Set();
    const { data } = await roleMenuTreeselect(role.roleId);
    data.checkedKeys.forEach((v: string) => {
      formModal.value.menuIds.add(v);
    });
    showModal.value = true;
    treeData.value = treeData.value.map((e) => {
      e.selected = formModal.value.menuIds.has(e.key);
      if (e.children) {
        e.children = e.children.map((v) => {
          v.selected = formModal.value.menuIds.has(v.key);
          return v;
        });
      }
      return e;
    });
  };
</script>
