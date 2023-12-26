<template>
  <div v-if="show" class="column-config flex flex-s">
    <div class="flex flex-col w-60 h-70 gr-4 inner">
      <div class="head flex justify-between">
        <div>{{ t['列配置'] }}</div>
        <div>
          <a-tag color="red" @click="close">
            <IconClose />
          </a-tag>
        </div>
      </div>
      <div class="configured">
        <div class="title">{{ t['预览列表'] }}</div>
        <ul>
          <li v-for="(item, key) in field" :key="key">
            {{ item?.title || 'null' }}
          </li>
        </ul>
      </div>

      <div class="be-configured flex-1 flex gc-4">
        <div class="static-list">
          <div class="title">{{ t['静态字段列表'] }}</div>
          <ul class="list flex flex-col">
            <li
              v-for="(item, key) in staticColumns"
              :key="key"
              class="flex justify-between align-center"
              @click="selectStaticItem(item)"
            >
              <div>{{ item.title }}</div>
              <input
                :id="item.dataIndex"
                v-model="item.selected"
                type="checkbox"
              />
            </li>
          </ul>
        </div>
        <div class="dynamic-list flex-1">
          <div class="title">{{ t['动态字段列表'] }}</div>
          <ul v-if="dynamicList.length > 0">
            <li
              v-for="(item, key) in dynamicList"
              :key="key"
              class="flex justify-between"
              :class="{ active: isActive(item) }"
              @click="selectDynamicItem(item)"
            >
              <div class="column-title">{{ item.title }}</div>
            </li>
          </ul>
          <div v-else class="text-center"> {{ tc["空"] }} </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
  import { ref, onMounted, computed } from 'vue';
  import { getGoodsTableConfig } from '@/store/modules/form/form.utils';
  import { findGoodsExpandFields } from '@/api/service/goods/goods';
  import translate from '@/hook/useTranslate';
  import columns, { fixedFields, transferColumns } from '../columns';
  import { extendsFields, form } from '../form';

  const tableConfig = getGoodsTableConfig();
  const emit = defineEmits(['update:show']);

  const t = translate('商品信息');
  const tc = translate('公共模块');

  const props = defineProps<{
    show: boolean;
  }>();
  const dynamicList = ref<any[]>([]);

  const close = () => {
    emit('update:show', !props.show);
  };
  /* 判断动态列表是否激活 */
  const isActive = (item: any) => {
    return tableConfig.defaultField.find((e) => item.dataIndex === e);
  };
  onMounted(async () => {
    columns.value = [];
    // extendsFields.value =[]
    // dynamicList.value =[]

    const { data } = await findGoodsExpandFields(false);
    extendsFields.value = data;

    extendsFields.value.forEach((v) => {
      columns.value.push({
        title: v.fieldName,
        dataIndex: v.fieldCode,
      });
    });
    columns.value = columns.value.concat(fixedFields);

    if (!form.value.expands.length) {
      form.value.expands = [];
    }
    dynamicList.value = extendsFields.value.map((e) => {
      return {
        title: e.fieldName,
        dataIndex: e.fieldCode,
        selected: !!columns.value.find((m) => {
          return m.dataIndex === e;
        }),
      };
    });
  });
  const selectStaticItem = (item: any) => {
    if (tableConfig.defaultField.findIndex((e) => e === item.dataIndex) < 0) {
      tableConfig.defaultField.unshift(item.dataIndex);
    } else {
      tableConfig.defaultField = tableConfig.defaultField.filter(
        (e) => e !== item.dataIndex
      );
    }
  };
  const selectDynamicItem = (item: any) => {
    if (tableConfig.defaultField.findIndex((e) => e === item.dataIndex) < 0) {
      tableConfig.defaultField.push(item.dataIndex);
    } else {
      tableConfig.defaultField = tableConfig.defaultField.filter(
        (e) => e !== item.dataIndex
      );
    }
  };
  const staticColumns = computed(() => {
    return transferColumns().map((e) => {
      return {
        title: e.label,
        selected: !!tableConfig.defaultField.find((m) => {
          return m === e.value;
        }),
        dataIndex: e.value,
      };
    });
  });
  const field = computed(() => {
    return tableConfig.defaultField
      .map((e) => {
        const staticFields = columns.value.find((m) => {
          return m.dataIndex === e;
        });
        const dynamicFields = dynamicList.value.find((m) => {
          return m.dataIndex === e;
        });
        const item = {
          title: '',
          sort: -1,
          dataIndex: '',
        };
        if (staticFields) {
          item.dataIndex = staticFields.dataIndex || '';
          item.title = (staticFields.title as string) || '';
          item.sort = 1;
        } else if (dynamicFields) {
          item.dataIndex = dynamicFields.dataIndex || '';
          item.title = (dynamicFields.title as string) || '';
          item.sort = 2;
        }

        return item;
      })
      .filter((e) => {
        if (e.title) return e;
        return null;
      });
  });
</script>

<style lang="scss" scoped>
  @import './style';
</style>
