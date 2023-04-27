<template>
  <div class="app-container">
    <el-form
      :model="queryParams"
      ref="queryForm"
      :inline="true"
      v-show="showSearch"
      label-width="120px"
    >
      <el-form-item label="" prop="fieldCode">
        <el-input
          v-model="queryParams.fieldCode"
          :placeholder="t['请输入字段代码']"
          clearable
          size="small"
          @keyup.enter.native="handleQuery"
        />
      </el-form-item>
      <el-form-item label="" prop="fieldName">
        <el-input
          v-model="queryParams.fieldName"
          :placeholder="t['请输入字段名']"
          clearable
          size="small"
          @keyup.enter.native="handleQuery"
        />
      </el-form-item>
      <el-form-item label="" prop="status">
        <el-select
          v-model="queryParams.status"
          :placeholder="t['请选择使用状态']"
          clearable
          size="small"
        >
          <el-option
            v-for="dict in enableDisableOptions"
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
      <el-col :span="1.5">
        <el-button
          type="primary"
          plain
          icon="el-icon-plus"
          size="mini"
          @click="handleAdd"
          v-hasPermi="['goods:field:add']"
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
          v-hasPermi="['goods:field:edit']"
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
          v-hasPermi="['goods:field:remove']"
          >{{ tc["删除"] }}</el-button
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
      :data="fieldList"
      @selection-change="handleSelectionChange"
    >
      <el-table-column type="selection" width="50" align="center" />
      <el-table-column type="index" :index="tableIndex" width="30" />
      <el-table-column
        label="Id"
        align="center"
        prop="fieldId"
        v-if="columns[0].visible"
      />
      <el-table-column
        :label="t['字段代码']"
        align="center"
        prop="fieldCode"
        v-if="columns[1].visible"
      />
      <el-table-column
        :label="t['字段名']"
        align="center"
        prop="fieldName"
        v-if="columns[2].visible"
      />
      <el-table-column
        :label="t['使用状态']"
        align="center"
        prop="status"
        v-if="columns[3].visible"
      >
        <template slot-scope="scope">
          <el-switch
            v-model="scope.row.status"
            active-value="0"
            inactive-value="1"
            :disabled="scope.row.isDel != 'Y'"
            @change="handleStatusChange(scope.row)"
          ></el-switch>
        </template>
      </el-table-column>
      <!-- <el-table-column
        :label="t['可删除']"
        align="center"
        :formatter="yesnoFormat"
        prop="isDel"
        v-if="columns[4].visible"
      /> -->
      <el-table-column
        :label="t['备注']"
        align="center"
        prop="remark"
        v-if="columns[5].visible"
      />
      <el-table-column
        :label="t['操作']"
        align="center"
        class-name="small-padding fixed-width"
      >
        <template slot-scope="scope">
          <el-button
            size="mini"
            type="text"
            icon="el-icon-edit"
            :disabled="scope.row.isDel != 'Y'"
            @click="handleUpdate(scope.row)"
            v-hasPermi="['goods:field:edit']"
            >{{ tc["修改"] }}</el-button
          >
          <el-button
            size="mini"
            type="text"
            icon="el-icon-delete"
            :disabled="scope.row.isDel != 'Y'"
            @click="handleDelete(scope.row)"
            v-hasPermi="['goods:field:remove']"
            >{{ tc["删除"] }}</el-button
          >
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

    <!-- 添加或修改商品字段对话框 -->
    <el-dialog
      :title="title"
      :visible.sync="open"
      width="500px"
      append-to-body
      :close-on-click-modal="false"
    >
      <el-form ref="form" :model="form" :rules="rules" label-width="80px">
        <el-form-item :label="t['字段代码']" prop="fieldCode">
          <el-input
            v-model="form.fieldCode"
            :placeholder="t['请输入字段代码']"
            size="small"
          />
        </el-form-item>
        <el-form-item :label="t['字段名']" prop="fieldName">
          <el-input
            v-model="form.fieldName"
            :placeholder="t['请输入字段名']"
            size="small"
          />
        </el-form-item>
        <el-form-item :label="t['备注']" prop="remark">
          <el-input
            v-model="form.remark"
            type="textarea"
            :placeholder="t['请输入内容']"
          />
        </el-form-item>
      </el-form>
      <div slot="footer" class="dialog-footer">
        <el-button type="primary" @click="submitForm">{{
          tc["确定"]
        }}</el-button>
        <el-button @click="cancel">{{ tc["取消"] }}</el-button>
      </div>
    </el-dialog>
  </div>
</template>

<script>
import {
  listField,
  getField,
  delField,
  addField,
  updateField,
  verifyFieldCode,
  changeStatus,
} from "@/api/goods/field";

export default {
  name: "Field",
  data() {
    //字段唯一校验
    let validateFieldCode = (rule, value, callback) => {
      let fieldId = this.form.fieldId;
      let regExp = /^[0-9a-zA-Z_]{1,}$/;
      if (regExp.test(value) === false) {
        return callback(new Error("字段代码必须由字母数字下划线组成"));
      }
      //查询字段代码是否重复
      verifyFieldCode(fieldId, value).then((res) => {
        if (res.code == 200) {
          if (res.data) {
            callback("字段代码已经存在");
          } else {
            callback();
          }
        } else {
          this.$notify.error({
            title: "失败",
            message: "字段代码查询重复失败！",
            duration: 2000,
          });
        }
      });
    };
    return {
      // 遮罩层
      loading: true,
      // 导出遮罩层
      exportLoading: false,
      // 选中数组
      ids: [],
      //选中名称数组
      fieldNames: [],
      // 非单个禁用
      single: true,
      // 非多个禁用
      multiple: true,
      // 数据字典
      enableDisableOptions: [],
      yesnoOptions: [],
      // 显示搜索条件
      showSearch: true,
      // 总条数
      total: 0,
      // 商品字段表格数据
      fieldList: [],
      // 弹出层标题
      title: "",
      // 是否显示弹出层
      open: false,
      // 查询参数
      queryParams: {
        pageNum: 1,
        pageSize: 10,
        isAsc: "desc",
        orderByColumn: "field_id",
        fieldCode: undefined,
        fieldName: undefined,
        status: undefined,
      },
      // 列信息
      columns: [
        { key: 0, label: `Id`, visible: false },
        { key: 1, label: `字段代码`, visible: true },
        { key: 2, label: `字段名`, visible: true },
        { key: 3, label: `帐号状态`, visible: true },
        { key: 4, label: `可删除`, visible: true },
        { key: 5, label: `备注`, visible: true },
      ],
      // 表单参数
      form: {},
      // 表单校验
      rules: {
        fieldCode: [
          { required: true, message: "字段代码不能为空", trigger: "blur" },
          { required: true, trigger: "blur", validator: validateFieldCode },
        ],
        fieldName: [
          { required: true, message: "字段名称不能为空", trigger: "blur" },
        ],
      },
      t: null, //当前页面内容
      tc: null, //公共内容
    };
  },
  created() {
    this.t = this.$t("商品字段");
    this.tc = this.$t("公共模块");
    this.getList();
    this.getDicts("sys_yes_no").then((response) => {
      this.yesnoOptions = response.data;
    });
    this.getDicts("enable_disable").then((response) => {
      this.enableDisableOptions = response.data;
    });
  },
  methods: {
    tableIndex(index) {
      let curPage = this.queryParams.pageNum; //单前页码，具体看组件取值
      let limitPage = this.queryParams.pageSize; //每页条数，具体是组件取值
      return index + 1 + (curPage - 1) * limitPage;
    },
    /** 查询商品字段列表 */
    getList() {
      this.loading = true;
      listField(this.queryParams).then((response) => {
        this.fieldList = response.rows;
        this.total = response.total;
        this.loading = false;
      });
    },
    // 状态修改
    handleStatusChange(row) {
      let text = row.status === "0" ? "启用" : "停用";
      let textTip =
        row.status === "0" ? "" : "停用后会影响使用该字段的商品信息显示。";
      this.$confirm(
        "确认要" + text + '"' + row.fieldName + '"字段吗？' + textTip,
        this.tc["警告"],
        {
          confirmButtonText: "确定",
          cancelButtonText: "取消",
          type: "warning",
        }
      )
        .then(function () {
          return changeStatus(row.fieldId, row.status);
        })
        .then(() => {
          this.msgSuccess(text + "成功");
        })
        .catch(function () {
          row.status = row.status === "0" ? "1" : "0";
        });
    },
    // 菜单状态字典翻译
    yesnoFormat(row, column) {
      return this.selectDictLabel(this.yesnoOptions, row.isDel);
    },
    // 取消按钮
    cancel() {
      this.open = false;
      this.reset();
    },
    // 表单重置
    reset() {
      this.form = {
        fieldId: undefined,
        fieldCode: undefined,
        fieldName: undefined,
        status: "0",
        isDel: undefined,
        createBy: undefined,
        createTime: undefined,
        updateBy: undefined,
        updateTime: undefined,
        remark: undefined,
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
      let idDel = true;
      let fieldNames = [];
      this.ids = selection.map((item) => {
        if ("N" == item.isDel) {
          idDel = false;
        }
        fieldNames.push(item.fieldName);
        return item.fieldId;
      });
      this.fieldNames = fieldNames;
      if (idDel) {
        this.single = selection.length !== 1;
        this.multiple = !selection.length;
      } else {
        this.single = true;
        this.multiple = true;
      }
    },
    /** 新增按钮操作 */
    handleAdd() {
      this.reset();
      this.open = true;
      this.title = this.t["添加商品字段"];
    },
    /** 修改按钮操作 */
    handleUpdate(row) {
      this.reset();
      const fieldId = row.fieldId || this.ids;
      getField(fieldId).then((response) => {
        this.form = response.data;
        this.open = true;
        this.title = this.t["修改商品字段"];
      });
    },
    /** 提交按钮 */
    submitForm() {
      this.$refs["form"].validate((valid) => {
        if (valid) {
          if (this.form.fieldId != null) {
            updateField(this.form).then((response) => {
              this.msgSuccess(this.tc["修改成功"]);
              this.open = false;
              this.getList();
            });
          } else {
            addField(this.form).then((response) => {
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
      const fieldIds = row.fieldId || this.ids;
      this.$confirm(this.tc["是否确认删除"], this.tc["警告"], {
        confirmButtonText: "确定",
        cancelButtonText: "取消",
        type: "warning",
      })
        .then(function () {
          return delField(fieldIds);
        })
        .then(() => {
          this.getList();
          this.msgSuccess(this.tc["删除成功"]);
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
