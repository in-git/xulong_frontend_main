<template>
  <div class="device text-12 p-2" v-hotkey="keymap">
    <base-container>
      <div class="text-bold text-24">价签设备管理</div>

      <div class="flex mt-4 justify-between">
        <div class="flex align-center gc-4">
          <el-button
            type="primary"
            size="mini"
            @click="$router.push('/price-template/priceTag')"
          >
            <i class="el-icon-plus"></i>
            <span>添加价签</span>
          </el-button>
          <div>
            <el-button plain size="mini">批量绑定[excel]</el-button>
          </div>
        </div>

        <div class="flex align-center">
          <div class="text-nowrap mr-4 text-gray relative">
            <el-button
              size="mini"
              type="info"
              @click="isShowArea = true"
              icon="el-icon-s-platform"
            >
              <span>基站绑定</span>
              {{ getChecked().length }}
            </el-button>
            <el-tooltip content="F4">
              <el-button
                size="mini"
                type="warning"
                @click="refresh"
                icon="el-icon-refresh"
              >
                <span>刷新价签</span>
              </el-button>
            </el-tooltip>

            <el-button
              type="primary"
              size="mini"
              @click="showFilter"
              icon="el-icon-sort"
            >
              筛选
            </el-button>

            <div class="filter absolute p-4" v-if="filter.show">
              <!--  -->
              <div class="f-title flex justify-between align-center">
                <div class="text-bold">按绑定状态筛选</div>
                <div @click="closeFilter" class="cursor-pointer">
                  <i class="el-icon-circle-close text-16 text-gray"></i>
                </div>
              </div>
              <ul>
                <li
                  class="cursor-pointer px-4 flex justify-between align-center"
                  v-for="(v, k) in filter.list"
                  :key="k"
                  :class="{ active: filter.active === k }"
                  @click="execFilterAction(v, k)"
                >
                  <span v-text="v.text"></span>
                  <i
                    class="el-icon-check text-white"
                    v-if="filter.active === k"
                  ></i>
                </li>
              </ul>
              <div class="f-title text-bold">价签尺寸筛选</div>
              <ul class="flex flex-wrap gc-1">
                <li
                  v-for="(item, k) in resolutionList"
                  :key="k"
                  @click="filterBySize(item, k)"
                >
                  <el-tag
                    :type="currentResolutionIndex == k ? 'primary' : 'info'"
                    size="mini"
                    class="cursor-pointer"
                  >
                    {{
                      item.width +
                      "x" +
                      item.height +
                      "(" +
                      item.description +
                      ")"
                    }}
                  </el-tag>
                </li>
              </ul>
            </div>
          </div>
          <el-input
            v-model="tagCode"
            size="mini"
            class="mr-2"
            placeholder="根据价签ID进行搜索"
            @keydown.enter="search"
          ></el-input>
          <el-button type="primary" size="mini" @click="search">搜索</el-button>
        </div>
      </div>
    </base-container>
    <div class="flex mb-4 gc-4">
      <span class="ml-4">
        <span>共计</span>
        <el-tag v-text="queryParams.total"></el-tag>
        <span>个价签</span>
      </span>
      <el-tooltip effect="dark" content="快捷键ctrl+a" placement="top-start">
        <div class="ml-4 flex align-center">
          <span v-if="isSelectAll"> 反选</span>
          <span v-else>全选</span>

          <el-switch
            class="ml-2"
            v-model="isSelectAll"
            @change="invertSelection"
          ></el-switch>
        </div>
      </el-tooltip>
      <div v-if="getChecked().length > 1" class="flex align-center">
        <div class="text-gray mr-4 text-10">
          <span>共选中</span>
          <span class="text-blue">{{ getChecked().length }}</span>
          <span>项</span>
        </div>
        <el-dropdown trigger="click">
          <el-button size="mini" class="mr-2">
            <span>批量操作</span>
            <i class="el-icon-arrow-down el-icon--right"></i>
          </el-button>
          <el-dropdown-menu slot="dropdown">
            <el-dropdown-item plain type="danger" size="mini">
              <el-button
                @click="deleteCheckedItems"
                type="text"
                class="text-center w-100 text-red"
              >
                批量删除
              </el-button>
            </el-dropdown-item>

            <el-dropdown-item>批量绑定[可视化]</el-dropdown-item>
            <el-dropdown-item plain type="info" size="mini">
              批量解绑商品
            </el-dropdown-item>
            <el-dropdown-item plain type="info" size="mini">
              批量解绑模板
            </el-dropdown-item>
          </el-dropdown-menu>
        </el-dropdown>
      </div>
    </div>
    <!--分割线 -->
    <el-divider class="my-1"></el-divider>

    <!-- 卡片列表 -->
    <base-container class="p-2">
      <div class="card-list">
        <ul v-if="comDevicedList.length > 0">
          <li
            class="relative flex-1 bg-black"
            v-for="(v, k) in comDevicedList"
            :key="k"
            :class="[{ active: v.checked }]"
            @contextmenu="itemContextmenu(v)"
            @click="toggleChecked(v)"
            @dblclick="openBindView(v)"
          >
            <!-- 价签信息 -->
            <div
              class="
                text-center
                flex
                justify-between
                tag-info
                px-2
                py-1
                cursor-pointer
              "
            >
              <el-tooltip content="点击复制价签ID" placement="top-start">
                <div>
                  <el-tag
                    v-text="`ID:${v.tagCode}`"
                    size="mini"
                    @click.stop="copy(v.tagCode)"
                    class="text-black text-bold"
                  ></el-tag>
                </div>
              </el-tooltip>
            </div>
            <!-- 首页显示的图片 -->
            <div
              class="flex justify-between tag-photo cursor-pointer relative"
              :style="{ backgroundImage: `url(${v.imgSrc})` }"
              v-if="v.imgSrc"
            ></div>

            <!-- 没有图片显示的状态 -->
            <div
              class="
                flex
                justify-between
                no-tag-photo
                flex-s
                relative
                cursor-pointer
                text-10
              "
              v-else
            >
              <div class="outline py-1 px-4 mt-7 text-center">
                <div>
                  <i class="el-icon-info text-22 text-warning"></i>
                </div>
                <div class="mt-2">双击此处进行绑定</div>
              </div>
            </div>

            <!-- 商品名 -->
            <div class="mt-1 flex justify-between align-center px-2">
              <div class="flex">
                <div class="text-bold text-14 mr-2 flex align-center">
                  <div class="mr-2 goods-name text-nowrap">
                    <i class="el-icon-s-goods"></i>
                    <span v-if="v.goodsName" class="text-nowrap">
                      {{ v.goodsName }}
                    </span>
                    <span v-else class="text-red">未绑定</span>
                  </div>
                </div>
              </div>
              <div v-if="v.templateId" class="binding-tag flex flex-s">
                <el-tooltip
                  effect="dark"
                  :content="!!v.templateName ? v.templateName : '模板已删除'"
                  placement="top-start"
                >
                  <el-button size="mini" type="text" @click="editTemplate(v)">
                    <x-text
                      :text="v.templateName"
                      v-if="!!v.templateName && !!v.templateId"
                      class="text-gray"
                      :w="60"
                    ></x-text>
                    <span v-else class="text-red" @click.stop="router('/core')">
                      模板已删除
                    </span>
                  </el-button>
                </el-tooltip>
              </div>
              <div v-else class="text-gray">
                <el-button size="mini" type="text" @click="router('/core')">
                  <span class="text-gray">画模板</span>
                </el-button>
              </div>
            </div>
            <el-divider class="my-0"></el-divider>
            <!-- 底部信息 -->
            <div
              class="
                flex
                align-center
                justify-between
                text-center
                px-2
                tag-actions
              "
            >
              <div class="flex flex-col justify-between">
                <div class="text-center text-14 text-bold text-warning">-</div>
                <div>
                  <img
                    src="@/assets/images/temperature.svg"
                    alt="temperature"
                    width="14"
                  />
                </div>
              </div>

              <el-divider direction="vertical"></el-divider>
              <div class="flex flex-col justify-between">
                <div>
                  <span class="text-14 text-bold text-green">-</span>
                  <div>
                    <img
                      src="@/assets/images/battery.svg"
                      alt="battery"
                      width="6"
                    />
                  </div>
                </div>
              </div>
              <el-divider direction="vertical"></el-divider>
              <!-- 在线状态 -->
              <div class="flex align-center flex-col" v-if="v.status == 0">
                <el-tooltip content="在线" placement="top-start">
                  <img src="@/assets/images/router-online.svg" width="20" />
                </el-tooltip>
              </div>

              <!-- 离线状态 -->

              <!-- 在线状态 -->
              <div class="flex align-center flex-col cursor-pointer" v-else>
                <el-tooltip content=" 离线" placement="top-start">
                  <img src="@/assets/images/router.svg" width="20" />
                </el-tooltip>
              </div>
              <el-divider direction="vertical"></el-divider>
              <div ref="action">
                <el-tooltip
                  content="鼠标右键同样可以呼出"
                  placement="top-start"
                >
                  <el-button
                    type="primary"
                    size="mini"
                    @click.stop="itemContextmenu(v, k)"
                    class="py-1 px-2"
                  >
                    <span>操作</span>
                  </el-button>
                </el-tooltip>
              </div>
            </div>
          </li>
        </ul>
        <div v-else class="w-50 m-auto text-center">
          <empty :desc="'暂时没有发现价签'"></empty>
          <el-button
            type="primary"
            size="mini"
            class="mt-4"
            @click="router('/price-template/template-manager')"
          >
            <span>添加一个</span>
          </el-button>
        </div>
      </div>
    </base-container>

    <!-- 绑定 -->
    <div class="binding" v-if="binding.show">
      <div class="inner flex flex-col">
        <div class="flex justify-between nav py-4 px-4 align-center">
          <div class="text-16 text-bold">
            <i class="el-icon-aim mr-2"></i>
            <span>绑定商品</span>
          </div>
          <div class="flex align-center">
            <div class="flex align-center">
              <span class="px-4">价签ID</span>
              <x-text
                :text="binding.data.tagCode"
                class="binding-tag px-6 py-1 text-center"
                :w="140"
              ></x-text>
            </div>
            <div>
              <span class="px-4">分辨率</span>
              <span
                class="binding-tag px-6 py-1"
                v-text="comResolution(binding.data)"
              ></span>
            </div>
            <div>
              <span class="px-4">颜色</span>
              <span
                class="binding-tag px-6 py-1"
                v-text="binding.data.tagColor"
              ></span>
            </div>

            <div class="ml-8">
              <el-button
                circle
                size="mini"
                plain
                icon="el-icon-close"
                @click="closeBindingView"
              ></el-button>
            </div>
          </div>
        </div>
        <!-- 绑定模块 -->
        <div class="flex-1 flex binding-view">
          <div class="flex-2 p-4 bg-white">
            <div class="flex justify-between">
              <div class="text-bold">绑定商品</div>
            </div>

            <div class="flex justify-between align-center mt-4">
              <div class="flex align-center">
                <span
                  class="binding-tag px-6 py-1"
                  v-if="binding.data.goodsName"
                  v-text="binding.data.goodsName"
                ></span>
                <div v-else class="text-gray flex align-center">
                  <span class="text-gray mr-2">暂未绑定</span>
                </div>
              </div>

              <div>
                <!-- 切换绑定商品按钮 -->

                <el-button
                  icon="el-icon-link"
                  @click="showGoodsTable"
                  size="mini"
                  class="px-2 py-1"
                >
                  绑定
                </el-button>
              </div>
            </div>
            <el-divider class="my-4"></el-divider>

            <div>
              <span class="text-bold mr-2">模板列表</span>
              <span
                style="color: #ff006e"
                v-text="comResolution(binding.data)"
              ></span>
            </div>
            <ul class="template-list" v-if="binding.data.goodsId">
              <li
                class="mb-4 relative cursor-pointer preview-image"
                v-for="(v, k) in template.list"
                :key="k"
                @click="clickTplPreviewWithGoods(v, k)"
                :class="{ active: v.templateId === binding.data.templateId }"
                :style="{ backgroundImage: `url('${v.imgSrc}')` }"
              >
                <div
                  class="
                    template-name
                    px-2
                    text-gray
                    justify-between
                    flex
                    align-center
                  "
                >
                  <span v-text="v.templateName"></span>
                  <el-button
                    size="mini"
                    type="text"
                    @click="editTemplate(v)"
                    circle
                  >
                    <i class="el-icon-edit text-white"></i>
                  </el-button>
                </div>
              </li>
            </ul>

            <div v-else class="text-center">
              <img src="@/assets/images/empty-cat.svg" alt="cat" width="200" />
              <div class="text-gray mt-4">
                <div class="mb-2">需要先选择商品</div>
                <el-button
                  icon="el-icon-edit"
                  @click="showGoodsTable"
                  size="mini"
                  class="px-2 py-1"
                  type="primary"
                >
                  绑定商品
                </el-button>
              </div>
            </div>

            <div
              v-if="template.list.length === 0"
              class="text-center no-template flex flex-s mt-8"
            >
              <div>
                <div class="text-bold mb-4">没有找到匹配的模板</div>
                <div>
                  <el-button
                    @click="router('/core')"
                    size="mini"
                    class="px-2 py-1"
                    type="success"
                  >
                    立即创建
                  </el-button>
                </div>
              </div>
            </div>
          </div>
          <!-- 绑定商品模式-->
          <!-- 预览模式 ,-->
          <div class="flex-5 p-4 bg-white flex flex-col">
            <div class="flex-1 preview">
              <!-- 未绑定状态 -->
              <div
                class="empty flex flex-s flex-col h-100"
                v-if="modeOfView == 'unbinding'"
              >
                <img src="@/assets/images/empty-cat.svg" alt="empty-cat" />
                <div class="my-4">目前没有绑定商品</div>
                <el-button
                  type="primary"
                  class="px-4"
                  size="mini"
                  @click="showGoodsTable"
                >
                  立即绑定
                </el-button>
              </div>

              <!-- 商品列表 -->
              <div v-if="modeOfView == 'goods-table'">
                <ul>
                  <el-table
                    :data="goodsList"
                    style="width: 100%"
                    highlight-current-row
                    @current-change="selectGoods"
                  >
                    <el-table-column
                      prop="goodsName"
                      label="商品名字"
                      width="180"
                    >
                      <template slot-scope="scope">
                        <div v-if="scope.row.goodsName">
                          {{ scope.row.goodsName }}
                        </div>
                        <div v-else>没有商品名</div>
                      </template>
                    </el-table-column>
                    <el-table-column prop="salePrice" label="售价" width="180">
                    </el-table-column>
                    <el-table-column prop="createTime" label="创建时间">
                    </el-table-column>
                    <el-table-column prop="memberPrice" label="会员价">
                    </el-table-column>
                  </el-table>
                </ul>
              </div>

              <!-- 显示预览图 -->
              <div
                class="preview-image flex flex-s"
                v-if="modeOfView == 'preview-image'"
              >
                <el-image
                  :src="binding.preview"
                  style="width: 280px"
                  :preview-src-list="[binding.preview, binding.preview]"
                  :key="binding.preview"
                >
                </el-image>
              </div>

              <!-- 点击选择模板 -->
              <div
                class="has-binded flex-s text-gray"
                v-if="modeOfView == 'binding'"
              >
                <div class="text-center">
                  <img
                    src="@/assets/images/layout.svg"
                    alt="layout"
                    width="100"
                  />
                  <div class="mt-4 text-16 text-black text-bold">
                    在左侧选择模板进行预览
                  </div>
                </div>
              </div>
            </div>

            <!-- 绑定 -->
            <div class="binding-action flex justify-between">
              <div>
                <el-button type="info" size="mini">升级硬件</el-button>
                <el-button type="warning" size="mini">闪灯</el-button>
              </div>
              <el-button
                type="primary"
                size="mini"
                @click="saveAndSend"
                :disabled="!binding.data.goodsId || !binding.data.templateId"
              >
                保存&下发
              </el-button>
            </div>
          </div>
        </div>

        <!-- end -->
      </div>
    </div>

    <!-- 菜单 -->
    <drag :x="menu.x" :y="menu.y" v-show="menu.show" v-close>
      <div class="menu py-2" ref="menu">
        <ul>
          <li
            class="flex px-3 mb-1 cursor-pointer"
            v-for="(v, k) in menu.list"
            :key="k"
            @click="menuAction(v)"
          >
            <div class="text" v-text="v.text"></div>
          </li>
        </ul>
      </div>
    </drag>
    <!-- 进程 -->
    <!-- <el-dialog
      title="下发进程"
      :visible.sync="process.show"
      center
      style="top: 20%"
    >
      <el-steps
        :active="process.current"
        align-center
        finish-status="success"
        :space="200"
      >
        <el-step
          v-for="(item, k) in process.stepList"
          :key="k"
          :title="item.title"
          :description="item.desc"
        ></el-step>
      </el-steps>
      <span slot="footer" class="dialog-footer">
        <el-button @click="process.show = false">取 消</el-button>
        <el-button type="primary" @click="process.show = false"
          >确 定</el-button
        >
      </span>
    </el-dialog> -->
    <process v-if="process.show"></process>
    <!-- 帮助 -->
    <x-help :tips="'本页帮助'"></x-help>
    <x-area v-if="isShowArea" :tagList="getChecked()" />
  </div>
</template>

<script>
import xHelp from "@/views/components/x-help.vue";
import data from "./device";
import XImage from "@/views/components/x-image.vue";
import "in-less";
import xArea from "./x-area.vue";
import Process from "@/views/components/process.vue";
export default {
  components: { xHelp, XImage, xArea, Process },
  mixins: [data],
};
</script>
<style lang="scss" scoped>
@import "./index";
</style>