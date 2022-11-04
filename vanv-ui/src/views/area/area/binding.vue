<template>
  <div class="binding px-4">
    <el-card>
      <div class="mb-4 flex justify-between align-center">
        <div>新增基站</div>
        <el-button>新增基站</el-button>
      </div>
      <el-table :data="stationList" style="width: 100%">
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

    <el-card>
      <div class="flex justify-between align-center">
        <div>选择价签</div>
        <el-button @click="deleteStation(scope)" size="small" class="mb-4">
          选择价签
        </el-button>
      </div>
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
      <el-pagination layout="prev, pager, next" :total="1000"> </el-pagination>
    </el-card>

    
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
        isAsc: "desc",
        orderByColumn: "area_id",
        areaName: undefined,
        areaStation: undefined,
        areaPricetag: undefined,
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
    /* 删除基站 */
    deleteStation() {},
    /* 获取基站列表 */
    getStationList() {
      listStation().then((res) => {
        console.log(res.rows);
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
      listPriceTag({ pageSize: 5 }).then((res) => {
        this.queryParams.total = res.total;
        this.priceTagList = res.rows;
        console.log(this.priceTagList);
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
</style>
