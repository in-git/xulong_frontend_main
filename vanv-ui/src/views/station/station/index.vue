<template>
  <div class="app-container">
    <el-form :model="queryParams" ref="queryForm" :inline="true" v-show="showSearch" label-width="68px">
      <el-form-item label="" prop="stationName">
        <el-input
          v-model="queryParams.stationName"
          placeholder="请输入基站名称/id"
          clearable
          size="small"
          @keyup.enter.native="handleQuery"
        />
      </el-form-item>
      <el-form-item label="" prop="status">
        <el-select v-model="queryParams.status" placeholder="请选择状态" clearable size="small">
          <el-option
            v-for="dict in statusOptions"
            :key="dict.dictValue"
            :label="dict.dictLabel"
            :value="dict.dictValue"
          />
        </el-select>
      </el-form-item>
      <el-form-item>
        <el-button type="primary" icon="el-icon-search" size="mini" @click="handleQuery">搜索</el-button>
        <el-button icon="el-icon-refresh" size="mini" @click="resetQuery">重置</el-button>
      </el-form-item>
    </el-form>

    <el-row :gutter="10" class="mb8">
      <el-col :span="1.5">
        <el-button
          type="primary"
          plain
          icon="el-icon-plus"
          size="mini"
          @click="handleAdd"
          v-hasPermi="['station:station:add']"
        >新增</el-button>
      </el-col>
      <el-col :span="1.5">
        <el-button
          type="success"
          plain
          icon="el-icon-edit"
          size="mini"
          :disabled="single"
          @click="handleUpdate"
          v-hasPermi="['station:station:edit']"
        >修改</el-button>
      </el-col>
      <el-col :span="1.5">
        <el-button
          type="danger"
          plain
          icon="el-icon-delete"
          size="mini"
          :disabled="multiple"
          @click="handleDelete"
          v-hasPermi="['station:station:remove']"
        >删除</el-button>
      </el-col>
      <el-col :span="1.5">
        <el-button
          type="warning"
          plain
          icon="el-icon-download"
          size="mini"
		  :loading="exportLoading"
          @click="handleExport"
          v-hasPermi="['station:station:export']"
        >导出</el-button>
      </el-col>
      <right-toolbar :showSearch.sync="showSearch" @queryTable="getList" :columns="columns"></right-toolbar>
    </el-row>

    <el-table v-loading="loading" :data="stationList" @selection-change="handleSelectionChange">
      <el-table-column type="selection" width="55" align="center" />
	  <el-table-column type="index" :index="tableIndex" width="50"/>
      <el-table-column label="Id" align="center" prop="stationId" v-if="columns[0].visible"/>
      <el-table-column label="基站ID" align="center" prop="stationNum" v-if="columns[1].visible"/>
      <el-table-column label="基站名称" align="center" prop="stationName" v-if="columns[2].visible"/>
      <el-table-column label="基站IP" align="center" prop="stationIp" v-if="columns[3].visible"/>
      <el-table-column label="MAC地址" align="center" prop="mac" v-if="columns[4].visible"/>
      <el-table-column label="状态" align="center" prop="status" :formatter="statusFormat" v-if="columns[5].visible"/>
      <el-table-column label="入库时间" align="center" prop="createTime" width="180" v-if="columns[8].visible">
        <template slot-scope="scope">
          <span>{{ parseTime(scope.row.createTime) }}</span>
        </template>
      </el-table-column>
      <el-table-column label="信号范围内价签" align="center" prop="rangeTag" v-if="columns[6].visible"/>
      <el-table-column label="下发数据" align="center" prop="sendTimes" v-if="columns[7].visible"/>
      <el-table-column label="现存数据" align="center" prop="retainSend" v-if="columns[9].visible"/>
      <el-table-column label="操作" align="center" width="160" class-name="small-padding fixed-width">
        <template slot-scope="scope">
          <el-button
            size="mini"
            type="text"
            @click="handleClean(scope.row)"
          >清除数据</el-button>
          <el-button
            size="mini"
            type="text"
            icon="el-icon-edit"
            @click="handleUpdate(scope.row)"
            v-hasPermi="['station:station:edit']"
          >修改</el-button>
          <el-button
            size="mini"
            type="text"
            icon="el-icon-delete"
            @click="handleDelete(scope.row)"
            v-hasPermi="['station:station:remove']"
          >删除</el-button>
        </template>
      </el-table-column>
    </el-table>

    <pagination
      v-show="total>0"
      :total="total"
      :page.sync="queryParams.pageNum"
      :limit.sync="queryParams.pageSize"
      @pagination="getList"
    />

    <!-- 添加或修改基站管理对话框 -->
    <el-dialog :title="title" :visible.sync="open" width="500px" append-to-body>
<!--      <el-button v-if="form.stationId == undefined" type="primary" size="small" :loading="searching" @click="toSearch">区域网搜索</el-button>-->
      <el-table
        v-if="form.stationId == undefined"
        ref="singleTable"
        :data="tableData"
        highlight-current-row
        @row-click="handleCurrentChange"
        height="200"
        style="width: 100%;margin-bottom:20px">
        <el-table-column
          type="index"
          width="50">
        </el-table-column>
        <el-table-column
          property="stationNum"
          label="ID"
          width="120">
        </el-table-column>
        <el-table-column
          property="stationIp"
          label="IP"
          width="120">
        </el-table-column>
        <el-table-column
          property="mac"
          label="硬件编号">
        </el-table-column>
      </el-table>
      <el-form ref="form" :model="form" :rules="rules" label-width="80px">
        <el-form-item label="基站ID" prop="stationNum">
          <el-input v-model="form.stationNum" placeholder="请输入基站ID" />
        </el-form-item>
        <el-form-item label="基站名称" prop="stationName">
          <el-input v-model="form.stationName" placeholder="请输入基站名称" />
        </el-form-item>
        <el-form-item label="基站IP" prop="stationIp">
          <el-input v-model="form.stationIp" placeholder="请输入基站IP" />
        </el-form-item>
        <el-form-item label="硬件编号" prop="mac">
          <el-input v-model="form.mac" placeholder="请输入MAC地址" />
        </el-form-item>
      </el-form>
      <div slot="footer" class="dialog-footer">
        <el-button type="primary" @click="submitForm">确 定</el-button>
        <el-button @click="cancel">取 消</el-button>
      </div>
    </el-dialog>
  </div>
</template>

<script>
import { listStation, getStation, delStation, addStation, updateStation, exportStation,
  checkExist, getStationNews, cleanSendQueue } from "@/api/station/station";

export default {
  name: "Station",
  components: {
  },
  data() {
    let idExist = (rule, value, callback) => {
      checkExist({ stationNum: value, stationId: this.form.stationId }).then(res => {
        if (res.data) {
          callback(new Error('基站id已存在!'))
        } else {
          callback()
        }
      })
    };
    return {
      // 遮罩层
      loading: true,
      // 导出遮罩层
      exportLoading: false,
      // 选中数组
      ids: [],
      // 非单个禁用
      single: true,
      // 非多个禁用
      multiple: true,
      // 显示搜索条件
      showSearch: true,
      // 总条数
      total: 0,
      // 基站管理表格数据
      stationList: [],
      tableData: [],
      // 弹出层标题
      title: "",
      // 是否显示弹出层
      open: false,
      // 状态字典
      statusOptions: [],
      // 查询参数
      queryParams: {
        pageNum: 1,
        pageSize: 10,
          isAsc: 'desc',
          orderByColumn: 'station_id',
        stationName: undefined,
        status: undefined,
      },
      // 列信息
      columns: [
        { key: 0, label: `主键`, visible: false },
        { key: 1, label: `基站ID`, visible: true },
        { key: 2, label: `基站名称`, visible: true },
        { key: 3, label: `基站IP`, visible: true },
        { key: 4, label: `MAC地址`, visible: true },
        { key: 5, label: `状态`, visible: true },
        { key: 6, label: `信号范围内价签`, visible: true },
        { key: 7, label: `下发数据`, visible: true },
        { key: 8, label: `入库时间`, visible: true },
        { key: 9, label: `现存数据`, visible: true },
      ],
      // 表单参数
      form: {},
      // 表单校验
      rules: {
        stationNum: [
          { required: true, message: "基站ID不能为空", trigger: "blur" },
          { validator: idExist, trigger: 'blur'}
        ],
        stationName: [
          { required: true, message: "基站名称不能为空", trigger: "blur" }
        ],
        stationIp: [
          { required: true, message: "基站IP不能为空", trigger: "blur" },
          { pattern: /^((2[0-4]\d|25[0-5]|[01]?\d\d?)\.){3}(2[0-4]\d|25[0-5]|[01]?\d\d?)$/, message: "ip地址有误", trigger: "blur"}
        ],
      },
      searching: false,
      searchTimes: 0
    };
  },
  created() {
    this.queryParams.status = this.$route.query && this.$route.query.status
    this.getList();
    this.getDicts("online_status").then(response => {
      this.statusOptions = response.data;
    });
  },
  methods: {
    tableIndex(index) {
        let curPage = this.queryParams.pageNum; //单前页码，具体看组件取值
        let limitPage = this.queryParams.pageSize; //每页条数，具体是组件取值
        return index + 1 + (curPage - 1) * limitPage;
    },
    /** 查询基站管理列表 */
    getList() {
      this.loading = true;
      listStation(this.queryParams).then(response => {
        this.stationList = response.rows;
        this.total = response.total;
        this.loading = false;
      });
    },
    // 状态字典翻译
    statusFormat(row, column) {
      return this.selectDictLabel(this.statusOptions, row.status);
    },
    // 取消按钮
    cancel() {
      this.open = false;
      this.reset();
    },
    // 表单重置
    reset() {
      this.form = {
        stationId: undefined,
        stationNum: undefined,
        stationName: undefined,
        stationIp: undefined,
        mac: undefined
      };
      this.resetForm("form");
    },
    /** 搜索按钮操作 */
    handleQuery() {
      this.queryParams.pageNum = 1;
      this.getList();
    },
    /** 重置按钮操作 */
    resetQuery() {
      this.resetForm("queryForm");
      this.queryParams.status = null;
      this.handleQuery();
    },
    // 多选框选中数据
    handleSelectionChange(selection) {
      this.ids = selection.map(item => item.stationId)
      this.single = selection.length!==1
      this.multiple = !selection.length
    },
    /** 新增按钮操作 */
    handleAdd() {
      this.reset();
      this.listNewStation()
      this.open = true;
      this.title = "添加基站管理";
    },
    /** 修改按钮操作 */
    handleUpdate(row) {
      this.reset();
      const stationId = row.stationId || this.ids
      getStation(stationId).then(response => {
        this.form = response.data;
        this.open = true;
        this.title = "修改基站管理";
      });
    },
    /** 提交按钮 */
    submitForm() {
      this.$refs["form"].validate(valid => {
        if (valid) {
          if (this.form.stationId != null) {
            updateStation(this.form).then(response => {
              this.msgSuccess("修改成功");
              this.open = false;
              this.getList();
            });
          } else {
            addStation(this.form).then(response => {
              this.msgSuccess("新增成功");
              this.open = false;
              this.getList();
            });
          }
        }
      });
    },
    /** 删除按钮操作 */
    handleDelete(row) {
      const stationIds = row.stationId || this.ids;
      this.$confirm('是否确认删除基站管理编号为"' + stationIds + '"的数据项?', "警告", {
          confirmButtonText: "确定",
          cancelButtonText: "取消",
          type: "warning"
        }).then(function() {
          return delStation(stationIds);
        }).then(() => {
          this.getList();
          this.msgSuccess("删除成功");
        })
    },
    handleClean(row) {
      const stationIds = row.stationId || this.ids;
      this.$confirm('是否确认清空下发数据?', "警告", {
        confirmButtonText: "确定",
        cancelButtonText: "取消",
        type: "warning"
      }).then(function() {
        return cleanSendQueue(stationIds);
      }).then(() => {
        this.getList();
        this.msgSuccess("清除数据成功");
      })
    },
    /** 导出按钮操作 */
    handleExport() {
      const queryParams = this.queryParams;
      this.$confirm('是否确认导出所有基站管理数据项?', "警告", {
          confirmButtonText: "确定",
          cancelButtonText: "取消",
          type: "warning"
        }).then(() => {
          this.exportLoading = true;
          return exportStation(queryParams);
        }).then(response => {
          this.download(response.msg);
          this.exportLoading = false;
        })
    },
    handleCurrentChange(row) {
      this.form.stationNum = row.stationNum
      this.form.stationIp = row.stationIp
      this.form.mac = row.mac
    },
    toSearch() {
      this.searching = true
      this.searchTimes = 10;
      this.tableData = []
      this.searchStation()
    },
    searchStation() {
      setTimeout(() => {
        if (this.searchTimes-- != 1) {
          this.tableData.push({
            stationNum: "1234" + this.searchTimes, stationIp: "192.168.1." + this.searchTimes, mac: "52145848" + this.searchTimes
          })
          this.searchStation()
        } else {
          this.searching = false
        }
      }, 1000)
    },
    listNewStation() {
      getStationNews().then(res => {
        this.tableData = res.data
      })
    }
  }
};
</script>
