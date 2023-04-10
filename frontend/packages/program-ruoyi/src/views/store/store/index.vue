<template>
  <div class="app-container">
    <el-form
      :model="queryParams"
      ref="queryForm"
      :inline="true"
      v-show="showSearch"
      label-width="120px"
    >
      <el-form-item :label="t['门店名称']" prop="storeName">
        <el-input
          v-model="queryParams.storeName"
          :placeholder="t['请输入门店名称']"
          clearable
          size="small"
          @keyup.enter.native="handleQuery"
        />
      </el-form-item>
      <el-form-item :label="tc['门店管理者']" prop="storeManager">
        <el-input
          v-model="queryParams.storeManager"
          :placeholder="t['请输入门店管理者']"
          clearable
          size="small"
          @keyup.enter.native="handleQuery"
        />
      </el-form-item>
      <el-form-item :label="t['联系电话']" prop="telephone">
        <el-input
          v-model="queryParams.telephone"
          :placeholder="t['请输入联系电话']"
          clearable
          size="small"
          @keyup.enter.native="handleQuery"
        />
      </el-form-item>
      <!-- <el-form-item label="门店设备数" prop="equipmentCount">
        <el-input
          v-model.number="queryParams.equipmentCount"
          placeholder="请输入门店设备数"
          clearable
          size="small"
          @keyup.enter.native="handleQuery"
        />
      </el-form-item> -->
      <el-form-item>
        <el-button
          type="primary"
          icon="el-icon-search"
          size="mini"
          @click="handleQuery"
          >{{ tc["搜索"] }}</el-button
        >
        <el-button icon="el-icon-refresh" size="mini" @click="resetQuery">
          {{ this.tc["重置"] }}
        </el-button>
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
          v-hasPermi="['store:store:add']"
          >{{ tc["新增"] }}</el-button
        >
      </el-col>
      <el-col :span="1.5">
        <el-button
          type="success"
          plain
          icon="el-icon-edit"
          size="mini"
          :disabled="single"
          @click="handleUpdate"
          v-hasPermi="['store:store:edit']"
          >{{ tc["修改"] }}
        </el-button>
      </el-col>
      <el-col :span="1.5">
        <el-button
          type="danger"
          plain
          icon="el-icon-delete"
          size="mini"
          :disabled="multiple"
          @click="handleDelete"
          v-hasPermi="['store:store:remove']"
          >{{ tc["删除"] }}</el-button
        >
      </el-col>
      <el-col :span="1.5">
        <el-button
          type="warning"
          plain
          icon="el-icon-download"
          size="mini"
          :loading="exportLoading"
          @click="handleExport"
          v-hasPermi="['store:store:export']"
          >{{ tc["导出"] }}
        </el-button>
      </el-col>
      <right-toolbar
        :showSearch.sync="showSearch"
        @queryTable="getList"
        :columns="columns"
      ></right-toolbar>
    </el-row>

    <el-table
      v-loading="loading"
      :data="storeList"
      @selection-change="handleSelectionChange"
    >
      <el-table-column type="selection" width="55" align="center" />
      <el-table-column type="index" :index="tableIndex" width="50" />
      <el-table-column
        :label="tc['门店ID']"
        align="center"
        prop="id"
        v-if="columns[0].visible"
      />
      <el-table-column
        :label="t['门店名称']"
        align="center"
        prop="storeName"
        v-if="columns[1].visible"
      />
      <el-table-column
        :label="t['门店管理者']"
        align="center"
        prop="storeManager"
        v-if="columns[2].visible"
      />
      <el-table-column
        :label="t['联系电话']"
        align="center"
        prop="telephone"
        v-if="columns[3].visible"
      />
      <el-table-column
        :label="t['门店设备数']"
        align="center"
        prop="equipmentCount"
        v-if="columns[4].visible"
      />
      <el-table-column
        :label="tc['创建时间']"
        align="center"
        prop="createTime"
        v-if="columns[5].visible"
      />
      <el-table-column
        :label="tc['更新时间']"
        align="center"
        prop="updateTime"
        v-if="columns[6].visible"
      />
      <el-table-column
        :label="tc['操作']"
        align="center"
        class-name="small-padding fixed-width"
      >
        <template slot-scope="scope">
          <el-button
            size="mini"
            type="text"
            icon="el-icon-edit"
            @click="handleUpdate(scope.row)"
            v-hasPermi="['store:store:edit']"
            >{{ tc["修改"] }}
          </el-button>
          <el-button
            size="mini"
            type="text"
            icon="el-icon-delete"
            @click="handleDelete(scope.row)"
            v-hasPermi="['store:store:remove']"
            >{{ tc["删除"] }}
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
      :prev-text="tc['上一页']"
      :next-text="tc['下一页']"
      layout="prev, pager"
    />

    <!-- 添加或修改门店对话框 -->
    <el-dialog :title="title" :visible.sync="open" width="500px" append-to-body>
      <el-form ref="form" :model="form" :rules="rules" label-width="80px">
        <el-form-item :label="t['门店名称']" prop="storeName">
          <el-input
            v-model="form.storeName"
            :placeholder="t['请输入门店名称']"
          />
        </el-form-item>
        <el-form-item :label="t['门店管理者']" prop="storeManager">
          <el-input
            v-model="form.storeManager"
            :placeholder="t['请输入门店管理者']"
          />
        </el-form-item>
        <el-form-item :label="t['联系电话']" prop="telephone">
          <el-input v-model="form.telephone" placeholder="请输入联系电话" />
        </el-form-item>
        <!-- <el-form-item label="门店设备数" prop="equipmentCount">
          <el-input
            v-model.number="form.equipmentCount"
            placeholder="请输入门店设备数"
            type="pasword"
          />
        </el-form-item> -->
        <el-form-item :label="t['用户名']" prop="username">
          <el-input v-model="form.username" :placeholder="t['请输入用户名']" />
        </el-form-item>
        <el-form-item :label="tc['密码']" prop="password">
          <el-input
            v-model="form.password"
            show-password
            :placeholder="t['请输入密码']"
          />
        </el-form-item>
      </el-form>
      <div slot="footer" class="dialog-footer">
        <el-button type="primary" @click="submitForm">
          {{ tc["确定"] }}
        </el-button>
        <el-button @click="cancel">{{ tc["取消"] }}</el-button>
      </div>
    </el-dialog>
  </div>
</template>

<script>
import {
  listStore,
  getStore,
  delStore,
  addStore,
  updateStore,
  exportStore,
} from "@/api/store/store";

export default {
  name: "Store",
  components: {},
  data() {
    return {
      // 当前模块翻译
      t: null,
      //公共模块翻译
      tc: null,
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
      // 门店表格数据
      storeList: [],
      // 弹出层标题
      title: "",
      // 是否显示弹出层
      open: false,
      // 查询参数
      queryParams: {
        pageNum: 1,
        pageSize: 10,
        isAsc: "desc",
        orderByColumn: "id",
        storeName: undefined,
        storeManager: undefined,
        telephone: undefined,
        equipmentCount: undefined,
      },
      // 列信息
      columns: [
        { key: 0, label: `门店ID`, visible: false },
        { key: 1, label: `门店名称`, visible: true },
        { key: 2, label: `门店管理者`, visible: true },
        { key: 3, label: `联系电话`, visible: true },
        { key: 4, label: `门店设备数`, visible: true },
        { key: 5, label: `创建时间`, visible: true },
        { key: 6, label: `更新时间`, visible: true },
      ],
      // 表单参数
      form: {},
      // 表单校验
      rules: {
        storeName: [
          { required: true, message: "门店名称不能为空", trigger: "blur" },
        ],
      },
    };
  },
  created() {
    this.getList();
    this.t = this.$t("门店管理");
    this.tc = this.$t("公共模块");
  },
  methods: {
    tableIndex(index) {
      let curPage = this.queryParams.pageNum; //单前页码，具体看组件取值
      let limitPage = this.queryParams.pageSize; //每页条数，具体是组件取值
      return index + 1 + (curPage - 1) * limitPage;
    },
    /** 查询门店列表 */
    getList() {
      this.loading = true;
      listStore(this.queryParams).then((response) => {
        this.storeList = response.rows;
        this.total = response.total;
        this.loading = false;
      });
    },
    // 取消按钮
    cancel() {
      this.open = false;
      this.reset();
    },
    // 表单重置
    reset() {
      this.form = {
        id: undefined,
        storeName: undefined,
        parentId: undefined,
        storeManager: undefined,
        telephone: undefined,
        equipmentCount: undefined,
        createTime: undefined,
        updateTime: undefined,
        username: undefined,
        password: undefined,
        user: undefined,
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
      this.handleQuery();
    },
    // 多选框选中数据
    handleSelectionChange(selection) {
      this.ids = selection.map((item) => item.id);
      this.single = selection.length !== 1;
      this.multiple = !selection.length;
    },
    /** 新增按钮操作 */
    handleAdd() {
      this.reset();
      this.open = true;
      this.title = "添加门店";
    },
    /** 修改按钮操作 */
    handleUpdate(row) {
      this.reset();
      const id = row.id || this.ids;
      getStore(id).then((response) => {
        this.form = response.data;
        this.open = true;
        this.form.username = row.user.userName;
        this.form.userId = row.user.userId;
        // this.form.password = row.user.password;
        this.title = "修改门店";
      });
    },
    /** 提交按钮 */
    submitForm() {
      this.$refs["form"].validate((valid) => {
        if (valid) {
          if (this.form.id != null) {
            updateStore(this.form).then((response) => {
              this.msgSuccess(this.tc["修改成功"]);
              this.open = false;
              this.getList();
            });
          } else {
            addStore(this.form).then((response) => {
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
      const ids = row.id || this.ids;
      this.$confirm(this.tc["是否确认删除"], this.tc["警告"], {
        confirmButtonText: this.tc["确定"],
        cancelButtonText: this.tc["取消"],
        type: "warning",
      })
        .then(function () {
          return delStore(ids);
        })
        .then(() => {
          this.getList();
          this.msgSuccess(this.tc["删除成功"]);
        });
    },
    /** 导出按钮操作 */
    handleExport() {
      const queryParams = this.queryParams;
      this.$confirm("是否确认导出", "警告", {
        confirmButtonText: this.tc["确定"],
        cancelButtonText: this.tc["取消"],
        type: "warning",
      })
        .then(() => {
          this.exportLoading = true;
          return exportStore(queryParams);
        })
        .then((response) => {
          this.download(response.msg);
          this.exportLoading = false;
        });
    },
  },
};
</script>
