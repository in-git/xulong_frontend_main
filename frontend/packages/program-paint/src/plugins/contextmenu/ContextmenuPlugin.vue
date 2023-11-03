<template>
  <div
    v-if="show"
    class="in-contextmenu"
    :style="style"
    :class="[
      theme,
      klass,
      filterBoolean(shadow, 'has-shadow', 'no-shadow'),
      filterBoolean(hasBorder, 'has-border'),
    ]"
  >
    <ul
      v-for="(item, key) in data"
      :key="key"
      class="data-list relative w-100 h-100"
      @mouseleave="mouseleave(item)"
      @mouseenter="mouseenter(item)"
      @click="selectItem(item)"
    >
      <in-list
        :left-icon="item.icon"
        :title="item.title"
        :right-icon="rightIcon(item)"
      ></in-list>
      <in-contextmenu
        v-if="item.expand && item.children?.length"
        v-model:show="item.expand"
        :data="item.children"
        class="children"
        :expand="selfExpand"
        :has-border="true"
        :shadow="false"
        :class="[filterBoolean(expand || selfExpand, 'is-expand', 'no-expand')]"
      />
    </ul>
  </div>
</template>

<script setup lang="ts">
  import { computed, onMounted, onUnmounted, ref } from 'vue';
  import './index.scss';
  import { filterBoolean } from '@/utils/utils';
  import inList from './list/index.vue';

  /**
   * 描述:属性变量
   */
  /* 菜单栏的宽度 */
  const THIS_WIDTH = 200;
  const selfExpand = ref();
  const rightIcon = (item: any) => {
    if (item.rightIcon) {
      return item.rightIcon;
    }
    if (!item.children || item.children.length === 0) {
      // eslint-disable-next-line consistent-return
      return;
    }
    if (props.expand || selfExpand.value) {
      return item.expand ? 'chevron-down' : 'chevron-right';
    }
    return 'chevron-right';
  };
  const emit = defineEmits(['onSelect', 'update:show']);
  const props = defineProps({
    data: {
      type: Array<any>,
    },
    show: {
      type: [Boolean, Object],
      default: false,
    },
    theme: {
      type: String,
      default: 'light',
    },
    rightIcon: {
      type: String,
      default: '',
    },
    shadow: {
      type: Boolean,
      default: true,
    },
    expand: {
      type: Boolean,
      default: false,
    },
    dence: {
      type: Boolean,
      default: false,
    },
    hasBorder: {
      type: Boolean,
      default: false,
    },
  });
  /**
   * 描述:触发某一项
   */
  const selectItem = (item: any) => {
    if (!item.children || item.children.length === 0) item.exec();
    emit('update:show', false);
  };

  /* 点击外部关闭 */
  function mousedown(e: MouseEvent) {
    const target = e.target as HTMLElement;
    e.cancelBubble = false;
    const contenxtmenu = document.querySelector('.in-contextmenu');
    if (!contenxtmenu?.contains(target)) {
      emit('update:show', false);
    }
  }

  /**
   * 描述:点击右键触发
   */
  function contextmenu() {
    const evt = window.event as MouseEvent;
    const target = evt.target as HTMLElement;
    if (!target.hasAttribute('data-contextmenu')) {
      emit('update:show', false);
      return;
    }

    // evt.preventDefault();
    window.addEventListener('click', mousedown);
    window.addEventListener('mouseup', mouseup);
    offset.value.x = evt.x;
    offset.value.y = evt.y;
    emit('update:show', true);
  }
  function mouseup() {
    window.removeEventListener('mousedown', mousedown);
    window.removeEventListener('mouseup', mouseup);
  }
  /*
  鼠标移出菜单
 */
  const mouseleave = (item: any) => {
    item.expand = false;
    selfExpand.value = false;
  };

  const mouseenter = (item: any) => {
    item.expand = true;
    if (!item.children) return;
    const length = item.children?.length;
    const { x: left } = offset.value;
    if (left + length * THIS_WIDTH > window.innerWidth) {
      selfExpand.value = true;
    }
  };
  /**
   * 描述:样式相关
   *
   */
  const offset = ref({
    x: 0,
    y: 0,
  });

  const style = computed(() => {
    const { x, y } = offset.value;

    if (x + THIS_WIDTH > window.innerWidth) {
      // eslint-disable-next-line vue/no-side-effects-in-computed-properties
      offset.value.x = window.innerWidth - THIS_WIDTH;
    }

    if (!props.data) return;
    const itemHeight = !props.dence ? 24 : 36;
    const height = props.data.length * itemHeight;
    if (y + height > window.innerHeight) {
      // eslint-disable-next-line vue/no-side-effects-in-computed-properties
      offset.value.y = window.innerHeight - +height;
    }
    // eslint-disable-next-line consistent-return
    return {
      left: `${offset.value.x}px`,
      top: `${offset.value.y}px`,
    };
  });
  const klass = computed(() => {
    return [props.theme ? 'light' : 'dark'];
  });

  onMounted(() => {
    window.addEventListener('contextmenu', contextmenu);
  });
  onUnmounted(() => {
    window.removeEventListener('contextmenu', contextmenu);
  });
</script>

<script lang="ts">
  export default {
    name: 'InContextmenu',
  };
</script>
