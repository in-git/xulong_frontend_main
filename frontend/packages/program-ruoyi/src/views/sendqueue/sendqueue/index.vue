<template>
  <div class="app-container">
    <el-form
      :model="queryParams"
      ref="queryForm"
      :inline="true"
      v-show="showSearch"
      label-width="120px"
    >
      <el-form-item label="" prop="tagCode">
        <el-input
          v-model="queryParams.tagCode"
          :placeholder="t['请输入价签ID']"
          clearable
          size="small"
          @keyup.enter.native="handleQuery"
        />
      </el-form-item>
      <el-form-item label="" prop="status">
        <el-select
          v-model="queryParams.status"
          :placeholder="t['请选择刷新状态']"
          clearable
          size="small"
        >
          <el-option
            v-for="dict in refreshStatusOptions"
            :key="dict.dictValue"
            :label="dict.dictLabel"
            :value="dict.dictValue"
          />
        </el-select>
      </el-form-item>
      <el-form-item>
        <el-button
          type="primary"
          icon="el-icon-search"
          size="mini"
          @click="handleQuery"
          >{{ tc["搜索"] }}</el-button
        >
        <el-button icon="el-icon-refresh" size="mini" @click="resetQuery">{{
          tc["重置"]
        }}</el-button>
      </el-form-item>
    </el-form>

    <el-row :gutter="10" class="mb8">
      <el-col :span="1.5" v-if="false">
        <el-button
          type="primary"
          plain
          icon="el-icon-plus"
          size="mini"
          @click="handleAdd"
          v-hasPermi="['sendqueue:sendqueue:add']"
          >{{ tc["新增"] }}</el-button
        >
      </el-col>
      <el-col :span="1.5" v-if="false">
        <el-button
          type="success"
          plain
          icon="el-icon-edit"
          size="mini"
          :disabled="single"
          @click="handleUpdate"
          v-hasPermi="['sendqueue:sendqueue:edit']"
          >{{ tc["修改"] }}</el-button
        >
      </el-col>
      <el-col :span="1.5">
        <el-button
          type="danger"
          plain
          icon="el-icon-delete"
          size="mini"
          :disabled="multiple"
          @click="handleDelete"
          v-hasPermi="['sendqueue:sendqueue:remove']"
          >{{ tc["删除"] }}</el-button
        >
      </el-col>
      <el-col :span="1.5" v-if="false">
        <el-button
          type="warning"
          plain
          icon="el-icon-download"
          size="mini"
          :loading="exportLoading"
          @click="handleExport"
          v-hasPermi="['sendqueue:sendqueue:export']"
        >
          {{ tc["导出"] }}</el-button
        >
      </el-col>
      <right-toolbar
        :showSearch.sync="showSearch"
        @queryTable="getList"
        :columns="comColumns"
      ></right-toolbar>
    </el-row>
    <el-table
      v-loading="loading"
      :data="sendqueueList"
      @selection-change="handleSelectionChange"
    >
      <el-table-column type="selection" width="55" align="center" />
      <el-table-column type="index" :index="tableIndex" width="50" />
      <el-table-column
        label="Id"
        align="center"
        prop="queueId"
        v-if="columns[0].visible"
      />
      <el-table-column
        :label="t['价签ID']"
        align="center"
        prop="tagCode"
        v-if="columns[1].visible"
      >
        <template slot-scope="scope">
          <span class="text-nowrap">{{ scope.row.tagCode }}</span>
        </template>
      </el-table-column>
      <el-table-column
        :label="t['价签尺寸']"
        align="center"
        prop="resolutionDesc"
        v-if="columns[2].visible"
      >
        <template slot-scope="scope">
          <span class="text-nowrap">{{ scope.row.resolutionDesc }}</span>
        </template>
      </el-table-column>
      <el-table-column
        :label="t['商品名称']"
        align="center"
        prop="goodsName"
        v-if="columns[3].visible"
      />
      <el-table-column
        :label="t['条形码']"
        align="center"
        prop="barCode"
        v-if="columns[4].visible"
      />
      <el-table-column
        :label="t['零售价']"
        align="center"
        prop="retailPrice"
        v-if="columns[5].visible"
      />
      <el-table-column
        :label="t['基站编号']"
        align="center"
        prop="stationNum"
        v-if="columns[6].visible"
      />
      <el-table-column
        :label="t['下发时间']"
        align="center"
        prop="sendTime"
        width="180"
        v-if="columns[7].visible"
      >
        <template slot-scope="scope">
          <span>{{ parseTime(scope.row.sendTime) }}</span>
        </template>
      </el-table-column>
      <el-table-column
        :label="t['完成时间']"
        align="center"
        prop="doneTime"
        width="180"
        v-if="columns[8].visible"
      >
        <template slot-scope="scope">
          <span>{{ parseTime(scope.row.doneTime) }}</span>
        </template>
      </el-table-column>
      <el-table-column
        :label="t['刷新状态']"
        align="center"
        prop="status"
        v-if="columns[9].visible"
      >
        <template slot-scope="scope">
          <!-- <span>{{ tc[statusList[scope.row.status]] }}</span> -->
          <span>{{ tc[statusList[scope.row.status]] }}</span>
        </template>
      </el-table-column>
      <el-table-column
        :label="t['操作']"
        align="center"
        class-name="small-padding fixed-width"
      >
        <template slot-scope="scope">
          <el-button
            size="mini"
            type="text"
            icon="el-icon-guide"
            :disabled="scope.row.status != '4'"
            @click="handleReissue(scope.row)"
            v-hasPermi="['sendqueue:sendqueue:reissue']"
            >{{ t["重新下发"] }}
          </el-button>
        </template>
      </el-table-column>
    </el-table>

    <pagination
      v-show="total > 0"
      :total="total"
      :page.sync="queryParams.pageNum"
      :limit.sync="queryParams.pageSize"
      @pagination="getList"
    />

    <!-- 添加或修改下发队列对话框 -->
    <!-- <el-dialog :title="title" :visible.sync="open" width="500px" append-to-body>
      <el-form ref="form" :model="form" :rules="rules" label-width="80px">
        <el-form-item label="价签编码" prop="tagCode">
          <el-input v-model="form.tagCode" placeholder="请输入价签编码" />
        </el-form-item>
        <el-form-item label="价签尺寸" prop="tagSize">
          <el-input v-model="form.tagSize" placeholder="请输入价签尺寸" />
        </el-form-item>
        <el-form-item label="商品名称" prop="goodsName">
          <el-input v-model="form.goodsName" placeholder="请输入商品名称" />
        </el-form-item>
        <el-form-item label="条形码" prop="barCode">
          <el-input v-model="form.barCode" placeholder="请输入条形码" />
        </el-form-item>
        <el-form-item label="零售价" prop="retailPrice">
          <el-input v-model="form.retailPrice" placeholder="请输入零售价" />
        </el-form-item>
        <el-form-item label="反馈基站编号" prop="stationNum">
          <el-input v-model="form.stationNum" placeholder="请输入基站编号" />
        </el-form-item>
        <el-form-item label="下发时间" prop="sendTime">
          <el-date-picker
            clearable
            size="small"
            v-model="form.sendTime"
            type="datetime"
            value-format="yyyy-MM-dd HH:mm:ss"
            placeholder="选择下发时间"
          >
          </el-date-picker>
        </el-form-item>
        <el-form-item label="完成时间" prop="doneTime">
          <el-date-picker
            clearable
            size="small"
            v-model="form.doneTime"
            type="datetime"
            value-format="yyyy-MM-dd HH:mm:ss"
            placeholder="选择完成时间"
          >
          </el-date-picker>
        </el-form-item>
        <el-form-item
          label="刷新状态(1待更新 2更新中 3已更新 4已过期)"
          prop="status"
        >
          <el-select
            v-model="form.status"
            placeholder="请选择刷新状态(1待更新 2更新中 3已更新 4已过期)"
          >
            <el-option label="请选择字典生成" value="" />
          </el-select>
        </el-form-item>
        <el-form-item label="下发的数据" prop="sendJson">
          <el-input
            v-model="form.sendJson"
            type="textarea"
            placeholder="请输入内容"
          />
        </el-form-item>
        <el-form-item label="创建者" prop="createBy">
          <el-input v-model="form.createBy" placeholder="请输入创建者" />
        </el-form-item>
        <el-form-item label="创建时间" prop="createTime">
          <el-date-picker
            clearable
            size="small"
            v-model="form.createTime"
            type="datetime"
            value-format="yyyy-MM-dd HH:mm:ss"
            placeholder="选择创建时间"
          >
          </el-date-picker>
        </el-form-item>
        <el-form-item label="更新者" prop="updateBy">
          <el-input v-model="form.updateBy" placeholder="请输入更新者" />
        </el-form-item>
        <el-form-item label="更新时间" prop="updateTime">
          <el-date-picker
            clearable
            size="small"
            v-model="form.updateTime"
            type="datetime"
            value-format="yyyy-MM-dd HH:mm:ss"
            placeholder="选择更新时间"
          >
          </el-date-picker>
        </el-form-item>
      </el-form>
      <div slot="footer" class="dialog-footer">
        <el-button type="primary" @click="submitForm">确 定</el-button>
        <el-button @click="cancel">取 消</el-button>
      </div>
    </el-dialog> -->
  </div>
</template>

<script>
import {
  listSendqueue,
  getSendqueue,
  delSendqueue,
  addSendqueue,
  updateSendqueue,
  exportSendqueue,
  reissue,
} from "@/api/sendqueue/sendqueue";

export default {
  name: "Sendqueue",
  components: {},
  data() {
    return {
      statusList: {
        0: "加入队列",
        1: "待更新",
        2: "更新中",
        3: "已更新",
        4: "已过期",
      },
      t: null, //当前页面内容
      tc: null, //公共内容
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
      // 下发队列表格数据
      sendqueueList: [],
      refreshStatusOptions: [],
      tagResolutionOptions: [],
      // 弹出层标题
      title: "",
      // 是否显示弹出层
      open: false,
      // 查询参数
      queryParams: {
        pageNum: 1,
        pageSize: 10,
        isAsc: "desc",
        orderByColumn: "queue_id",
        tagCode: undefined,
        status: undefined,
      },
      // 列信息
      columns: [
        { key: 0, label: `Id`, visible: false },
        { key: 1, label: `价签ID`, visible: true },
        { key: 2, label: `价签尺寸`, visible: true },
        { key: 3, label: `商品名称`, visible: true },
        { key: 4, label: `条形码`, visible: true },
        { key: 5, label: `零售价`, visible: false },
        { key: 6, label: `基站编号`, visible: true },
        { key: 7, label: `下发时间`, visible: true },
        { key: 8, label: `完成时间`, visible: true },
        { key: 9, label: `刷新状态`, visible: true },
      ],
      // 表单参数
      form: {},
      // 表单校验
      rules: {},
    };
  },
  created() {
    this.t = this.$t("下发队列");
    this.tc = this.$t("公共模块");
    this.queryParams.status = this.$route.query && this.$route.query.status;
    this.getList();

    this.getDicts("tag_resolution").then((response) => {
      this.tagResolutionOptions = response.data;
    });

    this.getDicts("refresh_status").then((response) => {
      this.refreshStatusOptions = response.data;
    });
  },
  methods: {
    tableIndex(index) {
      let curPage = this.queryParams.pageNum; //单前页码，具体看组件取值
      let limitPage = this.queryParams.pageSize; //每页条数，具体是组件取值
      return index + 1 + (curPage - 1) * limitPage;
    },
    /** 查询下发队列列表 */
    getList() {
      this.loading = true;
      listSendqueue(this.queryParams).then((response) => {
        this.sendqueueList = response.rows.filter((data) => {
          return data;
        });
        this.total = response.total;
        this.loading = false;
      });
    },
    // 价签分辨率（尺寸）字典翻译
    resolutionFormat(row, column) {
      return this.selectDictLabel(this.tagResolutionOptions, row.tagResolution);
    },
    // 刷新状态字典翻译
    refreshStatusFormat(row, column) {
      let txt = this.selectDictLabel(this.refreshStatusOptions, row.status);
      if (txt == this.t["已过期"] || this.t["已超时"]) {
        txt = `<span style="color:red">${txt}</span>`;
      }
      return txt;
    },
    // 取消按钮
    cancel() {
      this.open = false;
      this.reset();
    },
    // 表单重置
    reset() {
      this.form = {
        queueId: undefined,
        tagCode: undefined,
        tagSize: undefined,
        goodsName: undefined,
        barCode: undefined,
        retailPrice: undefined,
        stationNum: undefined,
        sendTime: undefined,
        doneTime: undefined,
        status: undefined,
        sendJson: undefined,
        createBy: undefined,
        createTime: undefined,
        updateBy: undefined,
        updateTime: undefined,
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
      this.ids = selection.map((item) => item.queueId);
      this.single = selection.length !== 1;
      this.multiple = !selection.length;
    },
    /** 新增按钮操作 */
    handleAdd() {
      this.reset();
      this.open = true;
      this.title = "添加下发队列";
    },
    /** 修改按钮操作 */
    handleUpdate(row) {
      this.reset();
      const queueId = row.queueId || this.ids;
      getSendqueue(queueId).then((response) => {
        this.form = response.data;
        this.open = true;
        this.title = "修改下发队列";
      });
    },
    /** 提交按钮 */
    submitForm() {
      this.$refs["form"].validate((valid) => {
        if (valid) {
          if (this.form.queueId != null) {
            updateSendqueue(this.form).then((response) => {
              this.msgSuccess(this.tc["修改成功"]);
              this.open = false;
              this.getList();
            });
          } else {
            addSendqueue(this.form).then((response) => {
              this.msgSuccess(this.tc["新增成功"]);
              this.open = false;
              this.getList();
            });
          }
        }
      });
    },
    /** 删除按钮操作 */
    handleDelete(row) {
      const queueIds = row.queueId || this.ids;
      this.$confirm(this.tc["是否确认删除"], this.tc["警告"], {
        confirmButtonText: "确定",
        cancelButtonText: "取消",
        type: "warning",
      })
        .then(function () {
          return delSendqueue(queueIds);
        })
        .then(() => {
          this.getList();
          this.msgSuccess(this.tc["删除成功"]);
        });
    },
    /** 导出按钮操作 */
    handleExport() {
      const queryParams = this.queryParams;
      this.$confirm("是否确认导出所有下发队列数据项?", this.tc["警告"], {
        confirmButtonText: "确定",
        cancelButtonText: "取消",
        type: "warning",
      })
        .then(() => {
          this.exportLoading = true;
          return exportSendqueue(queryParams);
        })
        .then((response) => {
          this.download(response.msg);
          this.exportLoading = false;
        });
    },
    /** 重新下发 */
    handleReissue(row) {
      const queryParams = this.queryParams;
      this.$confirm("是否确认重新下发队列数据项?", this.tc["警告"], {
        confirmButtonText: "确定",
        cancelButtonText: "取消",
        type: "warning",
      }).then(() => {
        const queueId = row.queueId || this.ids;
        reissue(queueId).then((response) => {
          this.msgSuccess("操作成功");
          this.getList();
        });
      });
    },
  },
  computed: {
    comColumns() {
      return this.columns.filter((item) => {
        item.label = this.t[item.label];
        return item;
      });
    },
  },
};
</script>
