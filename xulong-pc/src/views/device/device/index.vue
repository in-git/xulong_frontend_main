<template>
  <div class="device text-12 p-2" v-hotkey="keymap">
    <base-container>
      <div class="text-bold text-24">{{ t["价签设备管理"] }}</div>

      <div class="flex mt-4 justify-between">
        <div class="flex align-center gc-4">
          <el-button
            type="primary"
            size="mini"
            @click="$router.push('/price-template/priceTag')"
          >
            <i class="el-icon-plus"></i>
            <span>{{ t["添加价签"] }}</span>
          </el-button>
          <div>
            <el-button plain size="mini" @click="batchBinding.show = true">
              {{ t["批量绑定"] }}
            </el-button>

            <!-- <el-button size="mini" @click="help.show = true">
              {{ t["打开帮助"] }}
            </el-button> -->
          </div>
        </div>

        <div class="flex align-center">
          <div class="text-nowrap mr-4 text-gray relative">
            <el-tooltip content="F4">
              <el-button
                size="mini"
                type="warning"
                @click="refresh"
                icon="el-icon-refresh"
              >
                <span> {{ t["刷新价签"] }} </span>
              </el-button>
            </el-tooltip>

            <el-button
              type="primary"
              size="mini"
              @click="showFilter"
              icon="el-icon-sort"
            >
              {{ t["筛选"] }}
            </el-button>

            <div class="filter absolute p-4" v-if="filter.show">
              <!--  -->
              <div class="f-title flex justify-between align-center">
                <div class="text-bold">{{ t["按绑定状态筛选"] }}</div>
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
                  <span>{{ t[v.text] }}</span>
                  <i
                    class="el-icon-check text-white"
                    v-if="filter.active === k"
                  ></i>
                </li>
              </ul>
              <div class="f-title text-bold">{{ t["价签尺寸筛选"] }}</div>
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
                      "[" +
                      item.description +
                      "]"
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
            :placeholder="t['根据价签ID进行搜索']"
            @change="search"
          ></el-input>
          <el-button type="primary" size="mini" @click="search">
            {{ tc["搜索"] }}
          </el-button>
        </div>
      </div>
    </base-container>
    <div class="flex mb-4 gc-4 align-center">
      <span class="ml-4 my-2">
        <span>{{ t["数量"] }}</span>
        <el-tag v-text="queryParams.total"></el-tag>
      </span>
      <el-tooltip
        effect="dark"
        :content="t['快捷键ctrl+a']"
        placement="top-start"
      >
        <div class="ml-4 flex align-center">
          <span v-if="isSelectAll"> {{ t["反选"] }} </span>
          <span v-else>{{ t["全选"] }}</span>

          <el-switch
            class="ml-2"
            v-model="isSelectAll"
            @change="invertSelection"
          ></el-switch>
        </div>
      </el-tooltip>
      <el-button size="mini" @click="loadAll">{{ t["加载所有"] }}</el-button>
      <div>
        <el-button type="info" size="mini" @click="updateDevice.show = true">
          {{ t["升级硬件"] }}
        </el-button>
      </div>
      <div v-if="getChecked().length > 1" class="flex align-center">
        <div class="text-gray mr-4 text-10 text-nowrap">
          <span>共选中</span>
          <span class="text-blue">{{ getChecked().length }}</span>
          <span>项</span>
        </div>
        <el-button size="mini" type="text" @click="light.show = true">{{
          t["批量闪灯"]
        }}</el-button>
        <el-button
          @click="deleteCheckedItems"
          type="text"
          class="text-center w-100 text-red"
        >
          {{ t["批量删除"] }}
        </el-button>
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
            <div class="mt-2 px-4">
              <div class="text-bold flex justify-left align-center">
                <div
                  class="cursor-pointer text-left"
                  @click.stop="copy(v.tagCode)"
                >
                  <span class="text-16">
                    {{
                      !!v.tagCode.slice(8, 18) ? v.tagCode.slice(8, 18) : "-"
                    }}
                  </span>
                  <div class="text-gray text-8">
                    {{ !!v.tagCode.slice(0, 8) ? v.tagCode.slice(0, 8) : "-" }}
                  </div>
                </div>
              </div>
              <el-divider class="my-2"></el-divider>
            </div>
            <!-- 首页显示的图片 -->
            <div
              class="flex flex-s tag-photo cursor-pointer px-4"
              v-if="v.imgSrc"
            >
              <el-image :src="v.imgSrc" fit="scale-down"></el-image>
            </div>

            <!-- 没有图片显示的状态 -->
            <div
              class="flex justify-between no-tag-photo flex-s relative cursor-pointer text-10"
              v-else
            >
              <div class="text-center">
                <div>
                  <i class="el-icon-info text-22 text-warning"></i>
                </div>
                <div class="mt-2">空价签</div>
              </div>
            </div>

            <!-- 信息列表 -->
            <div class="info-list">
              <div class="px-4 flex flex-col gr-2 justify-between">
                <el-divider class="my-2"></el-divider>
                <div class="flex info">
                  <div>{{ t["绑定商品"] }}</div>
                  <div class="text-gray info" v-if="v.goodsName">
                    {{ v.goodsName }}
                  </div>
                  <div v-else class="text-red">{{ t["未绑定"] }}</div>
                </div>
                <div class="flex info">
                  <div>{{ t["是否在线"] }}</div>
                  <div class="text-green" v-if="v.status == 0">
                    {{ t["在线"] }}
                  </div>
                  <div v-else class="info">{{ t["不在线"] }}</div>
                </div>
                <div class="flex info">
                  <div>{{ t["绑定模板"] }}</div>
                  <div class="text-gray" v-if="v.templateName">
                    {{ v.templateName }}
                  </div>
                  <div v-else>{{ t["未绑定模板"] }}</div>
                </div>
                <div class="flex info">
                  <div>{{ t["所属基站"] }}</div>
                  <div class="text-gray" v-if="v.stationName">
                    {{ v.stationName }}
                  </div>
                  <div v-else class="text-gray">{{ t["未绑定基站"] }}</div>
                </div>
                <div class="flex info">
                  <div>{{ t["信号"] }}</div>
                  <div class="text-gray" v-if="v.stationName">
                    <el-progress
                      :percentage="v.rssi ? v.rssi : 0"
                    ></el-progress>
                  </div>
                  <div v-else class="text-gray">{{ t["没有信号"] }}</div>
                </div>
              </div>
              <div class="actions py-1 mt-2 px-4 flex justify-between">
                <div>
                  <el-button
                    size="mini"
                    type="text"
                    circle
                    @click="lightShow(v)"
                    >{{ t["闪灯"] }}
                  </el-button>
                  <el-button
                    size="mini"
                    type="text"
                    circle
                    @click="updateDialog=true"
                    >{{ t["升级硬件"] }}
                  </el-button>
                </div>
                <el-button type="primary" size="mini" @click="openBindView(v)">
                  {{ t["绑定"] }}
                </el-button>
              </div>
            </div>
          </li>
        </ul>
        <div v-else class="w-50 m-auto text-center">
          <empty :desc="t['暂时没有发现价签']"></empty>
          <el-button
            type="primary"
            size="mini"
            class="mt-4"
            @click="router('/price-template/priceTag')"
          >
            <span>{{ t["添加一个"] }}</span>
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
            <span>{{ t["绑定商品"] }}</span>
          </div>
          <div class="flex align-center">
            <div class="flex align-center">
              <span class="px-4">{{ t["价签ID"] }}</span>
              <x-text
                :text="binding.data.tagCode"
                class="binding-tag px-6 py-1 text-center"
                :w="180"
              ></x-text>
            </div>
            <div>
              <span class="px-4">{{ t["分辨率"] }}</span>
              <span
                class="binding-tag px-6 py-1"
                v-text="comResolution(binding.data)"
              ></span>
            </div>
            <div>
              <span class="px-4">{{ t["颜色"] }}</span>
              <span class="binding-tag px-6 py-1">
                {{ tc[binding.data.tagColor] }}
              </span>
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
              <div class="text-bold">{{ t["绑定商品"] }}</div>
            </div>

            <div class="flex justify-between align-center mt-4">
              <div class="flex align-center">
                <span
                  class="binding-tag px-6 py-1"
                  v-if="binding.data.goodsName"
                  v-text="binding.data.goodsName"
                ></span>
                <div v-else class="text-gray flex align-center">
                  <span class="text-gray mr-2">{{ t["暂未绑定"] }}</span>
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
                  {{ t["绑定"] }}
                </el-button>
              </div>
            </div>
            <el-divider class="my-4"></el-divider>

            <div>
              <span class="text-bold mr-2">
                {{ t["模板列表"] }}{{ this.template.list.length }}
              </span>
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
                @dblclick="fastSendSave(v)"
              >
                <div
                  class="template-name px-2 text-gray justify-between flex align-center"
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
                <div class="mb-2">{{ t["需要先选择商品"] }}</div>
                <el-button
                  icon="el-icon-edit"
                  @click="showGoodsTable"
                  size="mini"
                  class="px-2 py-1"
                  type="primary"
                >
                  {{ t["绑定商品"] }}
                </el-button>
              </div>
            </div>

            <div
              v-if="template.list.length === 0"
              class="text-center no-template flex flex-s mt-8"
            >
              <div>
                <div class="text-bold mb-4">{{ t["没有找到匹配的模板"] }}</div>
                <div>
                  <el-button
                    @click="router('/core')"
                    size="mini"
                    class="px-2 py-1"
                    type="success"
                  >
                    {{ t["立即创建"] }}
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
                <div class="my-4">{{ t["目前没有绑定商品"] }}</div>
                <el-button
                  type="primary"
                  class="px-4"
                  size="mini"
                  @click="showGoodsTable"
                >
                  {{ t["立即绑定"] }}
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
                      :label="t['商品名字']"
                      width="180"
                    >
                      <template slot-scope="scope">
                        <div v-if="scope.row.goodsName">
                          {{ scope.row.goodsName }}
                        </div>
                        <div v-else>没有商品名</div>
                      </template>
                    </el-table-column>
                    <el-table-column
                      prop="salePrice"
                      :label="t['售价']"
                      width="180"
                    >
                    </el-table-column>
                    <el-table-column prop="createTime" :label="t['创建时间']">
                    </el-table-column>
                    <el-table-column prop="memberPrice" :label="t['会员价']">
                    </el-table-column>
                  </el-table>

                  <el-pagination
                    :page-size="binding.goods.pageSize"
                    layout="prev, next"
                    :total="binding.goods.total"
                    @prev-click="goodsPrevClick"
                    @next-click="goodsNextClick"
                  >
                  </el-pagination
                  >'
                </ul>
              </div>

              <!-- 显示预览图 -->
              <div
                class="preview-image flex flex-s"
                v-if="modeOfView == 'preview-image'"
              >
                <el-image
                  v-loading="binding.imageLoading"
                  :src="binding.preview"
                  style="width: 280px; min-height: 120px"
                  @load="binding.imageLoading = false"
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
                    {{ t["在左侧选择模板进行预览"] }}
                  </div>
                </div>
              </div>
            </div>

            <!-- 绑定 -->
            <div class="mt-2 text-right">
              <!-- <el-button size="mini" @click="toBase64">黑白</el-button> -->
              <el-button
                type="primary"
                size="mini"
                @click="saveAndSend"
                :disabled="!binding.data.goodsId || !binding.data.templateId"
              >
                {{ t["保存下发"] }}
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
            <div class="text" v-text="t[v.text]"></div>
          </li>
        </ul>
      </div>
    </drag>
    <!-- 帮助 -->
    <!-- <x-help :tips="'本页帮助'"></x-help> -->

    <!-- 闪灯 -->
    <el-dialog
      :title="t['闪灯配置']"
      :visible.sync="light.show"
      width="30%"
      center
    >
      <el-form label-width="80px" :model="light">
        <el-form-item :label="t['闪灯次数']">
          <el-input v-model="light.times"></el-input>
        </el-form-item>
        <el-form-item :label="t['闪灯颜色']">
          <el-select v-model="light.color" :placeholder="t['请选择']">
            <el-option
              v-for="item in colorList"
              :label="item.label"
              :value="item.value"
            >
            </el-option>
          </el-select>
        </el-form-item>
      </el-form>

      <span slot="footer" class="dialog-footer">
        <el-button size="mini" type="primary" @click="sendLightSign">
          {{ tc["确定"] }}
        </el-button>
      </span>
    </el-dialog>
<!-- 批量绑定 -->
    <el-dialog
      :title="t['批量绑定']"
      :visible.sync="batchBinding.show"
      width="30%"
      center
    >
      <FileUpload
        path="/priceTag/priceTag/upload"
        :data="{ type: 'bind' }"
        @downloadTemplate="upgrade"
      ></FileUpload>
    </el-dialog>
    <!-- 升级硬件 -->
    <el-dialog
      :title="t['升级硬件']"
      :visible.sync="updateDevice.show"
      width="30%"
      center
    >
      <FileUpload
        path="/priceTag/priceTag/upload"
        :fileType="['bin']"
        :data="{ type: 'firmware' }"
        @downloadTemplate="downloadBindedTemplate"
      />
    </el-dialog>

    <el-dialog
      :title="t['升级硬件']"
      :visible.sync="updateDialog"
      width="30%"
      center
    >
      <FileUpload
        path="/priceTag/priceTag/upload"
        :fileType="['bin']"
        :data="{ type: 'firmware' }"
        @downloadTemplate="downloadBindedTemplate"
      />
    </el-dialog>


  </div>
</template>

<script>
import xHelp from "@/components/Help/index.vue";
import data from "./device";
import "in-less";
import FileUpload from "@/components/FileUpload/index.vue";
export default {
  components: { xHelp, FileUpload },
  mixins: [data],
};
</script>
<style lang="scss" scoped>
@import "./index";
</style>
