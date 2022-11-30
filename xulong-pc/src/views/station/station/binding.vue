<template>
  <div class="binding px-4 mt-4">
    <el-card>
      <div class="mb-4 flex justify-between align-center">
        <div>
          <el-button
            @click="goBack"
            size="mini"
            icon="el-icon-back"
            circle
          ></el-button>
        </div>
      </div>
      <el-table :data="stationList" border fit>
        <el-table-column prop="stationNum" label="基站编号" width="180">
        </el-table-column>
        <el-table-column prop="stationName" label="基站名" width="180">
        </el-table-column>
        <el-table-column prop="stationIp" label="地址"> </el-table-column>
        <el-table-column prop="stationIp" label="操作">
          <template slot-scope="scope">
            <el-button type="text" @click="deleteStation(scope)" size="small">
              删除
            </el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>
    <el-divider>选择价签</el-divider>

    <!-- 这里读取当前区域下所有的价签 -->
    <el-card>
      <div class="flex justify-between align-center">
        <div>选择价签</div>
        <el-button @click="tagListForm.show = true" size="small" class="mb-4">
          选择价签
        </el-button>
      </div>
      <el-table :data="areaTagListTable.tagList" style="width: 100%">
        <el-table-column prop="tagCode" label="价签ID" width="180">
        </el-table-column>
        <el-table-column prop="resolutionDesc" label="价签尺寸" width="180">
        </el-table-column>
        <el-table-column prop="tagColor" label="颜色"> </el-table-column>
        <el-table-column prop="templateName" label="操作">
          <template slot-scope="scope">
            <el-button type="text" @click="deleteStation(scope)" size="small">
              删除
            </el-button>
          </template>
        </el-table-column>
      </el-table>
      <el-pagination
        layout="prev, pager, next"
        :current-page="areaTagListTable.tagQuery.pageNum"
        :page-count="areaTagListTable.tagQuery.total"
        @current-change="tagCurrentChange"
        v-show="areaTagListTable.tagList > 0"
      >
      </el-pagination>
    </el-card>

    <!-- 这里是价签列表.从这里选择新的价签 -->
    <el-dialog
      :visible.sync="tagListForm.show"
      width="1000px"
      title="选择价签"
      append-to-body
    >
      <el-card>
        <el-table :data="priceTagList" style="width: 100%">
          <el-table-column prop="tagCode" label="价签ID" width="180">
          </el-table-column>
          <el-table-column prop="resolutionDesc" label="价签尺寸" width="180">
          </el-table-column>
          <el-table-column prop="tagColor" label="颜色"> </el-table-column>
          <el-table-column prop="templateName" label="操作">
            <template slot-scope="scope">
              <el-button type="text" @click="deleteStation(scope)" size="small">
                删除
              </el-button>
            </template>
          </el-table-column>
        </el-table>
        <el-pagination
          layout="prev, pager, next"
          :current-page="tagListForm.tagQuery.pageNum"
          :page-count="tagListForm.tagQuery.total"
          @current-change="tagCurrentChange"
        >
        </el-pagination>
      </el-card>

      <div slot="footer" class="dialog-footer">
        <el-button type="primary">确 定</el-button>
        <el-button>取 消</el-button>
      </div>
    </el-dialog>
  </div>
</template>

<script>
import { listPriceTag } from "@/api/priceTag/priceTag";
import { listStation } from "@/api/station/station";
import { string } from "clipboard";
export default {
  props: {
    areaId: {
      type: string,
    },
  },
  data() {
    return {
      /* 区域下的所有价签 */
      areaTagListTable: {
        tagList: [],
        tagQuery: {
          pageNum: 1,
          pageSize: 8,
          total: 0,
        },
      },
      /* 价签列表,用于选择新价签 */
      tagListForm: {
        show: false,
        tagQuery: {
          pageNum: 1,
          pageSize: 8,
          total: 0,
        },
      },
      /* 当前已经选中的价签列表 */
      currentPriceTagList: [],
      /* 基站列表 */
      stationList: [],
      priceTagList: [],
      /* 绑定价签的模态框 */
      bindingPriceTag: false, // 查询参数
      queryParams: {
        pageNum: 1,
        pageSize: 5,
        total: 0,
      },

      // 列信息
      columns: [
        { key: 0, label: `主键`, visible: false },
        { key: 1, label: `区域名称`, visible: true },
        { key: 2, label: `基站标识`, visible: true },
        { key: 3, label: `价签标识`, visible: true },
        { key: 4, label: `备注`, visible: true },
      ],
      // 表单参数
      form: {},
      // 表单校验
      rules: {},
    };
  },
  methods: {
    goBack() {
      this.$parent.closeBindingVue();
    },
    tagCurrentChange(pageNum) {
      console.log(pageNum);
      this.tagListForm.tagQuery.pageNum = pageNum;
      this.getPriceTagList();
    },
    /* 删除基站 */
    deleteStation() {},
    /* 获取基站列表 */
    getStationList() {
      listStation().then((res) => {
        this.stationList = res.rows;
      });
    },
    /* 打开价签绑定的模态框 */
    openPriceTagModal() {
      this.bindingPriceTag = true;
    },
    /* 保存 */
    save() {
      this.bindingPriceTag = false;
      this.$message.info("保存成功");
    },
    /* 获取价签列表 */
    getPriceTagList() {
      listPriceTag(this.tagListForm.tagQuery).then((res) => {
        console.log(res.total);
        this.tagListForm.tagQuery.total = Math.floor(
          res.total / this.tagListForm.tagQuery.pageSize
        );
        this.priceTagList = res.rows;
      });
    },
    /* 价签表格选择变化的时候触发 */
    priceTagSelectionChange(val) {
      console.log(val);
    },
  },
  mounted() {
    this.getPriceTagList();
    this.getStationList();
  },
};
</script>

<style lang="scss" scoped>
.binding {
  position: absolute;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
  z-index: 10;
  background-color: white;
}
:v-deep table {
  table-layout: fixed !important;
}
</style>
