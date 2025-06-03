<template>
  <div class="flex overflow-hidden h-screen">
    <SidebarVue />
    <div class="flex-1 h-full w-full overflow-auto">
      <div class="sticky top-0 z-100">
        <HeadRight />
        <NavBar />
      </div>
      <router-view class="py-3 px-2"></router-view>
    </div>
  </div>
</template>

<script lang="ts" setup>
import HeadRight from "./head/MyHead.vue";
import NavBar from "./NavBar.vue";
import SidebarVue from "./sidebar/Sidebar.vue";
</script>

<style scoped lang="scss">
.drawer {
  z-index: 100;
}

.light {
  background-color: #f8f8f8;
}

.dark {
  background-color: #222;
}

.nav-top {
  position: sticky;
  top: 0;
  background-color: white;
  padding-top: 8px;
}
</style>
