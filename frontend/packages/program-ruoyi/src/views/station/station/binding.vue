<template>
  <div class="binding-station px-4 mt-4">
    <!-- 这里读取当前区域下所有的价签 -->
    <div class="flex justify-between align-center mb-4">
      <div>
        <el-button
          @click="goBack"
          size="mini"
          icon="el-icon-back"
          circle
        ></el-button>
        <span class="ml-4">{{ t['选择价签'] }}</span>
      </div>

      <el-button @click="tagListForm.show = true" size="small">
        {{ t['添加价签'] }}
      </el-button>
    </div>
    <el-table :data="tagList.list" style="width: 100%">
      <el-table-column align="center" prop="tagCode" :label="t['价签编码']">
      </el-table-column>
      <el-table-column align="center" prop="tagColor" :label="t['颜色']">
      </el-table-column>
      <el-table-column align="center" prop="templateName" :label="t['操作']">
        <template slot-scope="scope">
          <el-button type="text" @click="deleteStation(scope.row)" size="small">
            {{ tc['删除'] }}
          </el-button>
        </template>
      </el-table-column>
    </el-table>
    <el-pagination
      layout="prev, pager, next"
      :current-page="tagList.tagQuery.pageNum"
      :page-count="tagList.tagQuery.total"
      @current-change="stationPageChange"
      v-show="tagList.list.length > 0"
    >
    </el-pagination>
    <!-- 这里是价签列表.从这里选择新的价签 -->
    <el-dialog
      :visible.sync="tagListForm.show"
      width="1000px"
      :title="t['选择价签']"
      append-to-body
    >
      <el-card>
        <el-table :data="priceTagList" style="width: 100%">
          <el-table-column prop="tagCode" :label="['价签编码']" align="center">
          </el-table-column>
          <el-table-column
            prop="resolutionDesc"
            align="center"
            :label="t['价签尺寸']"
          >
          </el-table-column>
          <el-table-column prop="tagColor" :label="t['颜色']" align="center">
          </el-table-column>
          <el-table-column align="right">
            <!-- eslint-disable -->
            <template slot="header" slot-scope="scope">
              <div>
                <el-input
                  v-model="keywords"
                  size="mini"
                  placeholder="输入关键字搜索"
                  @input="searchTag"
                ></el-input>
              </div>
            </template>
            <template slot-scope="scope">
              <el-button size="mini" @click="addTag(scope.row)">
                {{ t['绑定价签'] }}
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
        <el-button type="primary">{{ tc['确定'] }}</el-button>
        <el-button @click="tagListForm.show = false"> {{ tc['取消'] }}</el-button>
      </div>
    </el-dialog>
  </div>
</template>

<script>
import { listPriceTag } from "@/api/priceTag/priceTag";
import { manageBind, manageList, manageUnbind } from "@/api/station/station";
import { string } from "clipboard";
export default {
  props: {
    stationNum: {
      type: string,
    },
  },
  data() {
    return {
      t:null,
      tc:null,
      keywords: "",
      /* 区域下的所有价签 */
      tagList: {
        list: [],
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
      stationQuery: {
        pageNum: 1,
        pageSize: 10,
        isAsc: "asc",
        orderByCloumn: "station_id",
      },
      // 列信息
      tagListcolumns: [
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
    /* 价签表格选择变化的时候触发 */
    stationPageChange(val) {
      this.stationQuery.pageNum = val;
      this.manageList();
    },
    /* 获取基站下对应的价签 */
    manageList() {
      let query = {
        ...this.stationQuery,
        stationNum: this.stationNum,
      };
      manageList(query).then((res) => {
        this.tagList.list = res.data.records;
        this.tagList.tagQuery.total = Math.ceil(res.data.total / 10);
      });
    },
    /* 添加价签 */
    addTag(row) {
      manageBind({
        stationNum: this.stationNum,
        tagCode: row.tagCode,
      }).then((res) => {
        if (res.code === 200) {
          this.tagListForm.show = false;
          this.$message.success("绑定成功");
          this.manageList();
        }
      });
    },
    goBack() {
      this.$parent.closeBindingVue();
    },
    tagCurrentChange(pageNum) {
      this.tagListForm.tagQuery.pageNum = pageNum;
      this.getPriceTagList();
    },
    /* 删除基站 */
    deleteStation(item) {
      manageUnbind({
        stationNum: this.stationNum,
        tagCode: item.tagCode,
      }).then((res) => {
        if (res.code === 200) {
            this.tagListForm.show = false;
          this.$message.success("成功解绑");
          this.manageList();
        }
      });
    },
    searchTag() {
      this.tagListForm.tagQuery.tagCode = this.keywords;
      this.getPriceTagList();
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
        this.tagListForm.tagQuery.total = Math.floor(
          res.total / this.tagListForm.tagQuery.pageSize
        );
        this.priceTagList = res.rows;
      });
    },
  },
  mounted() {
    this.getPriceTagList();
    this.manageList();
  },
  created(){
    this.t=this.$t("基站管理")
    this.tc=this.$t("公共模块")
  }
};
</script>

<style lang="scss" scoped>
.binding-station {
  position: absolute;
  top: 0;
  left: 0;
  width: 100%;
  height: 1000px !important;
  z-index: 10;
  background-color: white;
}
:v-deep table {
  table-layout: fixed !important;
}
</style>
