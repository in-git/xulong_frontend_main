<template>
  <div class="app-container">
    <el-form
      :model="queryParams"
      ref="queryForm"
      :inline="true"
      v-show="showSearch"
      label-width="68px"
    >
      <el-form-item label="价签code" prop="tagCode">
        <el-input
          v-model="queryParams.tagCode"
          placeholder="请输入价签code"
          clearable
          size="small"
          @keyup.enter.native="handleQuery"
        />
      </el-form-item>
      <el-form-item label="模板Id" prop="templateId">
        <el-input
          v-model="queryParams.templateId"
          placeholder="请输入模板Id"
          clearable
          size="small"
          @keyup.enter.native="handleQuery"
        />
      </el-form-item>
      <el-form-item label="价签分辨率" prop="tagResolution">
        <el-select
          v-model="queryParams.tagResolution"
          placeholder="请选择价签分辨率"
          clearable
          size="small"
        >
          <el-option
            :value="item.value"
            :label="item.label"
            v-for="(item, k) in resolutionList"
            :key="k"
          />
        </el-select>
      </el-form-item>
      <el-form-item label="价签颜色" prop="tagColor">
        <el-input
          v-model="queryParams.tagColor"
          placeholder="请输入价签颜色"
          clearable
          size="small"
          @keyup.enter.native="handleQuery"
        />
      </el-form-item>

      <el-form-item label="价签状态" prop="status">
        <el-select
          v-model="queryParams.status"
          placeholder="请选择价签状态"
          clearable
          size="small"
        >
          <el-option
            v-for="dict in statusOptions"
            :key="dict.dictValue"
            :label="dict.dictLabel"
            :value="dict.dictValue"
          />
        </el-select>
      </el-form-item>
      <el-form-item label="剩余电量" prop="soc">
        <el-input
          v-model="queryParams.soc"
          placeholder="请输入剩余电量"
          clearable
          size="small"
          @keyup.enter.native="handleQuery"
        />
      </el-form-item>
      <el-form-item label="摄氏温度" prop="centigrade">
        <el-input
          v-model="queryParams.centigrade"
          placeholder="请输入摄氏温度"
          clearable
          size="small"
          @keyup.enter.native="handleQuery"
        />
      </el-form-item>
      <el-form-item>
        <el-button
          type="primary"
          icon="el-icon-search"
          size="mini"
          @click="handleQuery"
          >搜索</el-button
        >
        <el-button icon="el-icon-refresh" size="mini" @click="resetQuery"
          >重置</el-button
        >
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
          v-hasPermi="['priceTag:priceTag:add']"
          >新增</el-button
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
          v-hasPermi="['priceTag:priceTag:edit']"
          >修改</el-button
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
          v-hasPermi="['priceTag:priceTag:remove']"
          >删除</el-button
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
          v-hasPermi="['priceTag:priceTag:export']"
          >导出</el-button
        >
      </el-col>
      <right-toolbar
        :showSearch.sync="showSearch"
        @queryTable="getList"
        :columns="columns"
      ></right-toolbar>
    </el-row>

    <el-table
      v-loading="loading"
      :data="priceTagList"
      @selection-change="handleSelectionChange"
    >
      <el-table-column type="selection" width="55" align="center" />
      <el-table-column type="index" :index="tableIndex" width="50" />
      <el-table-column
        label="价签Id"
        align="center"
        prop="tagId"
        v-if="columns[0].visible"
      />
      <el-table-column
        label="价签code"
        align="center"
        prop="tagCode"
        v-if="columns[1].visible"
      />
      <el-table-column
        label="商品Id"
        align="center"
        prop="goodsId"
        v-if="columns[2].visible"
      />
      <el-table-column
        label="模板Id"
        align="center"
        prop="templateId"
        v-if="columns[3].visible"
      />
      <el-table-column
        label="MAC地址"
        align="center"
        prop="mac"
        v-if="columns[4].visible"
      />
      <el-table-column
        label="价签分辨率"
        align="center"
        prop="tagResolution"
        v-if="columns[5].visible"
      />
      <el-table-column
        label="价签颜色"
        align="center"
        prop="tagColor"
        :formatter="tagColorFormat"
        v-if="columns[6].visible"
      />
      <el-table-column
        label="绑定时间"
        align="center"
        prop="bindingTime"
        width="180"
        v-if="columns[7].visible"
      >
        <template slot-scope="scope">
          <span>{{ parseTime(scope.row.bindingTime) }}</span>
        </template>
      </el-table-column>
      <el-table-column
        label="最近更新时间"
        align="center"
        prop="lastUpdateTime"
        width="180"
        v-if="columns[8].visible"
      >
        <template slot-scope="scope">
          <span>{{ parseTime(scope.row.lastUpdateTime) }}</span>
        </template>
      </el-table-column>
      <el-table-column
        label="最后在线时间"
        align="center"
        prop="lastOnlineTime"
        width="180"
        v-if="columns[9].visible"
      >
        <template slot-scope="scope">
          <span>{{ parseTime(scope.row.lastOnlineTime) }}</span>
        </template>
      </el-table-column>
      <el-table-column
        label="价签状态"
        align="center"
        prop="status"
        :formatter="statusFormat"
        v-if="columns[10].visible"
      />
      <el-table-column
        label="价签图片"
        align="center"
        prop="tagPhoto"
        v-if="columns[11].visible"
      />
      <el-table-column
        label="价签图片url"
        align="center"
        prop="imgSrc"
        v-if="columns[12].visible"
      >
        <template slot-scope="scope">
          <img :src="scope.row.imgSrc" v-if="scope.row.imgSrc" alt="imgSrc" width="100" />
          <span v-else>没有图片</span>
        </template>
      </el-table-column>
      <el-table-column
        label="剩余电量"
        align="center"
        prop="soc"
        v-if="columns[13].visible"
      />
      <el-table-column
        label="摄氏温度"
        align="center"
        prop="centigrade"
        v-if="columns[14].visible"
      />
      <el-table-column
        label="操作"
        align="center"
        class-name="small-padding fixed-width"
      >
        <template slot-scope="scope">
          <el-button
            size="mini"
            type="text"
            icon="el-icon-edit"
            @click="handleUpdate(scope.row)"
            v-hasPermi="['priceTag:priceTag:edit']"
            >修改</el-button
          >
          <el-button
            size="mini"
            type="text"
            icon="el-icon-delete"
            @click="handleDelete(scope.row)"
            v-hasPermi="['priceTag:priceTag:remove']"
            >删除</el-button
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
    />

    <!-- 添加或修改价签管理对话框 -->
    <el-dialog :title="title" :visible.sync="open" width="500px" append-to-body>
      <el-form ref="form" :model="form" :rules="rules" label-width="110px">
        <el-form-item label="价签ID" prop="tagCode">
          <el-input v-model="form.tagCode" placeholder="请输入价签code" />
        </el-form-item>
        <el-form-item label="价签分辨率" prop="tagResolution">
          <el-select
            v-model="form.tagResolution"
            placeholder="请选择价签分辨率"
            clearable
            size="small"
            @change="selectTagResolution"
          >
            <el-option
              :key="item.value"
              :label="item.label"
              :value="item.value"
              v-for="item in resolutionList"
            />

          </el-select>
        </el-form-item>
        <el-form-item label="价签颜色" prop="tagColor">
          <el-input v-model="form.tagColor" placeholder="请输入价签颜色" />
        </el-form-item>
        <el-form-item label="价签状态" prop="status">
          <el-select v-model="form.status" placeholder="请选择价签状态">
            <el-option
              v-for="dict in statusOptions"
              :key="dict.dictValue"
              :label="dict.dictLabel"
              :value="dict.dictValue"
            ></el-option>
          </el-select>
        </el-form-item>
        <el-form-item label="备注" prop="remark">
          <el-input
            v-model="form.remark"
            type="textarea"
            placeholder="请输入内容"
          />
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
import {
  listPriceTag,
  getPriceTag,
  delPriceTag,
  addPriceTag,
  updatePriceTag,
  exportPriceTag,
} from "@/api/priceTag/priceTag";
import XText from "@/views/core/components/x-text.vue";
import { listResolution } from "@/api/resolution/resolution";

export default {
  name: "PriceTag",
  components: { XText },
  data() {
    return {
      // 遮罩层
      loading: true,
      // 导出遮罩层
      exportLoading: false,
      // 选中数组
      ids: [],
      // 子表选中数据
      checkedEptResolution: [],
      // 非单个禁用
      single: true,
      // 非多个禁用
      multiple: true,
      // 显示搜索条件
      showSearch: true,
      // 总条数
      total: 0,
      // 价签管理表格数据
      priceTagList: [],
      // resolution表格数据
      eptResolutionList: [],
      // 弹出层标题
      title: "",
      // 是否显示弹出层
      open: false,
      // 价签颜色字典
      tagColorOptions: [],
      // 价签状态字典
      statusOptions: [],
      // 查询参数
      queryParams: {
        pageNum: 1,
        pageSize: 10,
        isAsc: "desc",
        orderByColumn: "tag_id",
        tagCode: undefined,
        templateId: undefined,
        tagResolution: undefined,
        tagColor: undefined,
        lastOnlineTime: undefined,
        status: undefined,
        tagPhoto: undefined,
        imgSrc: undefined,
        soc: undefined,
        centigrade: undefined,
      },
      // 列信息
      columns: [
        { key: 0, label: `价签Id`, visible: false },
        { key: 1, label: `价签code`, visible: true },
        { key: 2, label: `商品Id`, visible: true },
        { key: 3, label: `模板Id`, visible: true },
        { key: 4, label: `MAC地址`, visible: true },
        { key: 5, label: `价签分辨率`, visible: true },
        { key: 6, label: `价签颜色`, visible: true },
        { key: 7, label: `绑定时间`, visible: true },
        { key: 8, label: `最近更新时间`, visible: true },
        { key: 9, label: `最后在线时间`, visible: true },
        { key: 10, label: `价签状态`, visible: true },
        { key: 11, label: `价签图片`, visible: true },
        { key: 12, label: `价签图片url`, visible: true },
        { key: 13, label: `剩余电量`, visible: true },
        { key: 14, label: `摄氏温度`, visible: true },
      ],
      // 表单参数
      form: {},
      // 表单校验
      rules: {
        tagCode: [
          { required: true, message: "价签code不能为空", trigger: "blur" },
        ],
        tagResolution: [
          { required: true, message: "价签分辨率不能为空", trigger: "change" },
        ],
        tagColor: [
          { required: true, message: "价签颜色不能为空", trigger: "blur" },
        ],
      },
      /* 价签尺寸列表 */
      resolutionList: [],
    };
  },
  created() {
    this.listResolution();
    this.getList();
    this.getDicts("tag_color").then((response) => {
      this.tagColorOptions = response.data;
    });
    this.getDicts("online_status").then((response) => {
      this.statusOptions = response.data;
    });
  },
  methods: {
    selectTagResolution(v) {
      this.queryParams.tagResolution = v
    },
    /* 获取所有尺寸 */
    listResolution() {
      listResolution({}).then((res) => {
        /* 组装价签尺寸列表 */
        var rows = res.rows;
        for (const key in rows) {
          var { resolutionId, height, width, description } = rows[key];
          var item = {
            value: resolutionId,
            label: height + "x" + width + "(" + description + ")",
          };
          this.resolutionList.push(item);
        }
      });
    },
    tableIndex(index) {
      let curPage = this.queryParams.pageNum; //单前页码，具体看组件取值
      let limitPage = this.queryParams.pageSize; //每页条数，具体是组件取值
      return index + 1 + (curPage - 1) * limitPage;
    },
    /** 查询价签管理列表 */
    getList() {
      this.loading = true;
      listPriceTag(this.queryParams).then((response) => {
        this.priceTagList = response.rows;
        this.total = response.total;
        this.loading = false;
      });
    },
    // 价签颜色字典翻译
    tagColorFormat(row, column) {
      return this.selectDictLabel(this.tagColorOptions, row.tagColor);
    },
    // 价签状态字典翻译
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
        tagId: undefined,
        tagCode: undefined,
        goodsId: undefined,
        templateId: undefined,
        mac: undefined,
        tagResolution: undefined,
        tagColor: undefined,
        tagModel: undefined,
        bindingTime: undefined,
        lastUpdateTime: undefined,
        lastOnlineTime: undefined,
        status: undefined,
        createBy: undefined,
        createTime: undefined,
        tagPhoto: undefined,
        updateBy: undefined,
        updateTime: undefined,
        remark: undefined,
        imgSrc: undefined,
        soc: undefined,
        centigrade: undefined,
      };
      this.eptResolutionList = [];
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
      this.ids = selection.map((item) => item.tagId);
      this.single = selection.length !== 1;
      this.multiple = !selection.length;
    },
    /** 新增按钮操作 */
    handleAdd() {
      this.reset();
      this.open = true;
      this.title = "添加价签管理";
    },
    /** 修改按钮操作 */
    handleUpdate(row) {
      this.reset();
      const tagId = row.tagId || this.ids;
      console.log(tagId);
      getPriceTag(tagId).then((response) => {
        this.form = response.data;
        this.eptResolutionList = response.data.eptResolutionList;
        this.open = true;
        this.title = "修改价签管理";
      });
    },
    /** 提交按钮 */
    submitForm() {
      console.log(this.form);
      this.$refs["form"].validate((valid) => {
        if (valid) {
          this.form.eptResolutionList = this.eptResolutionList;
          if (this.form.tagId != null) {
            updatePriceTag(this.form).then((response) => {
              this.msgSuccess("修改成功");
              this.open = false;
              this.getList();
            });
          } else {
            addPriceTag(this.form).then((response) => {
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
      const tagIds = row.tagId || this.ids;
      this.$confirm(
        '是否确认删除价签管理编号为"' + tagIds + '"的数据项?',
        "警告",
        {
          confirmButtonText: "确定",
          cancelButtonText: "取消",
          type: "warning",
        }
      )
        .then(function () {
          return delPriceTag(tagIds);
        })
        .then(() => {
          this.getList();
          this.msgSuccess("删除成功");
        });
    },
    /** resolution序号 */
    rowEptResolutionIndex({ row, rowIndex }) {
      row.index = rowIndex + 1;
    },
    /** resolution添加按钮操作 */
    handleAddEptResolution() {
      let obj = {};
      obj.width = "";
      obj.height = "";
      obj.description = "";
      obj.dpi = "";
      obj.scale = "";
      this.eptResolutionList.push(obj);
    },
    /** resolution删除按钮操作 */
    handleDeleteEptResolution() {
      if (this.checkedEptResolution.length == 0) {
        this.$alert("请先选择要删除的resolution数据", "提示", {
          confirmButtonText: "确定",
        });
      } else {
        this.eptResolutionList.splice(
          this.checkedEptResolution[0].index - 1,
          1
        );
      }
    },
    /** 单选框选中数据 */
    handleEptResolutionSelectionChange(selection) {
      if (selection.length > 1) {
        this.$refs.eptResolution.clearSelection();
        this.$refs.eptResolution.toggleRowSelection(selection.pop());
      } else {
        this.checkedEptResolution = selection;
      }
    },
    /** 导出按钮操作 */
    handleExport() {
      const queryParams = this.queryParams;
      this.$confirm("是否确认导出所有价签管理数据项?", "警告", {
        confirmButtonText: "确定",
        cancelButtonText: "取消",
        type: "warning",
      })
        .then(() => {
          this.exportLoading = true;
          return exportPriceTag(queryParams);
        })
        .then((response) => {
          this.download(response.msg);
          this.exportLoading = false;
        });
    },
  },
};
</script>
