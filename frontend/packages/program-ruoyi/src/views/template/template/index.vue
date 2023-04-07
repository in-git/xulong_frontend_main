<template>
  <div class="app-container">
    <el-form
      :model="queryParams"
      ref="queryForm"
      :inline="true"
      v-show="showSearch"
      label-width="120px"
    >
      <el-form-item :label="t['模板名称']" prop="templateName">
        <el-input
          v-model="queryParams.templateName"
          :placeholder="t['请输入模板名称id']"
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
        >
          {{ tc["搜索"] }}
        </el-button>
        <el-button icon="el-icon-refresh" size="mini" @click="resetQuery">
          {{ tc["重置"] }}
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
          @click="$router.push('/core')"
          v-hasPermi="['template:template:add']"
        >
          {{ tc["新增"] }}
        </el-button>
      </el-col>
      <el-col :span="1.5">
        <el-button
          type="success"
          plain
          icon="el-icon-edit"
          size="mini"
          :disabled="single"
          @click="handleUpdate"
          v-hasPermi="['template:template:edit']"
        >
          {{ tc["修改"] }}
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
          v-hasPermi="['template:template:remove']"
          >{{ tc["删除"] }}
        </el-button>
      </el-col>
      <el-col :span="1.5">
        <el-button
          type="warning"
          plain
          icon="el-icon-download"
          size="mini"
          :loading="exportLoading"
          @click="handleExport"
          v-hasPermi="['template:template:export']"
        >
          {{ tc["导出"] }}
        </el-button>
      </el-col>
      <right-toolbar
        :showSearch.sync="showSearch"
        @queryTable="getList"
        :columns="comColumns"
      ></right-toolbar>
    </el-row>

    <el-table
      v-loading="loading"
      :data="templateList"
      @selection-change="handleSelectionChange"
    >
      <el-table-column type="selection" width="55" align="center" />
      <el-table-column type="index" :index="tableIndex" width="50" />
      <el-table-column
        :label="t['模板名称']"
        align="center"
        prop="templateName"
        v-if="columns[2].visible"
      />

      <el-table-column
        :label="t['价签分辨率']"
        align="center"
        prop="resolution"
        v-if="columns[3].visible"
      >
        <template slot-scope="scope">
          {{
            scope.row.resolutionWidth +
            "x" +
            scope.row.resolutionHeight +
            "(" +
            scope.row.resolutionDesc +
            ")"
          }}
        </template>
      </el-table-column>
      <el-table-column
        :label="t['价签颜色']"
        align="center"
        prop="templateColor"
        v-if="columns[4].visible"
      />
      <!-- <el-table-column label="模板状态" align="center" prop="templateStatus" v-if="columns[5].visible" /> -->
      <el-table-column
        :label="t['模板缩略图']"
        align="center"
        prop="templateData"
        v-if="columns[7].visible"
      >
        <template slot-scope="scope">
          <!-- <el-image
            :src="scope.row.imgSrc"
            style="width: 80px"
            :preview-src-list="[scope.row.imgSrc, scope.row.imgSrc]"
          >
          </el-image> -->
          <img :src="scope.row.imgSrc" alt="" height="80px">
          <!-- <img :src="scope.row.imgSrc" alt="imgSrc" width="100" /> -->
        </template>
      </el-table-column>
      <el-table-column
        :label="tc['操作']"
        align="center"
        class-name="small-padding fixed-width"
      >
        <template slot-scope="scope">
          <el-button
            size="mini"
            type="text"
            icon="el-icon-delete"
            @click="handleDelete(scope)"
            v-hasPermi="['template:template:remove']"
            >{{ tc["删除"] }}
          </el-button>
          <el-button
            size="mini"
            type="text"
            icon="el-icon-platform-eleme"
            @click="updateTemplateData(scope.row)"
            >{{ t["绘制"] }}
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

    <!-- 添加或修改模板管理对话框 -->
    <el-dialog
      :title="title"
      :visible.sync="open"
      width="500px"
      append-to-body
      :close-on-click-modal="false"
    >
      <el-form ref="form" :model="form" :rules="rules" label-width="120px">
        <el-form-item label="更新时间" prop="templateId">
          <el-input v-model="form.templateId" placeholder="请输入更新时间" />
        </el-form-item>
        <el-form-item label="模板名称" prop="templateName">
          <el-input v-model="form.templateName" placeholder="请输入模板名称" />
        </el-form-item>
        <el-form-item label="价签分辨率" prop="resolution">
          <el-select
            v-model="form.tagResolution"
            placeholder="请选择价签分辨率"
            clearable
            size="small"
          >
            <el-option
              :key="item.value"
              :label="item.label"
              :value="item.value"
              v-for="item in resolutionList"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="价签颜色" prop="templateColor">
          <el-input v-model="form.templateColor" placeholder="请输入价签颜色" />
        </el-form-item>
        <!-- <el-form-item label="模板状态">
          <el-radio-group v-model="form.templateStatus">
            <el-radio label="1"></el-radio>
            <el-radio label="1"></el-radio>
          </el-radio-group>
        </el-form-item> -->
        <el-form-item label="创建者" prop="createBy">
          <el-input v-model="form.createBy" placeholder="请输入创建者" />
        </el-form-item>
        <!-- <el-form-item label="创建时间" prop="createTime">
          <el-date-picker
            clearable
            size="small"
            v-model="form.createTime"
            type="datetime"
            value-format="yyyy-MM-dd HH:mm:ss"
            placeholder="选择创建时间"
          ></el-date-picker>
        </el-form-item> -->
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
          ></el-date-picker>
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
import { listResolution } from "@/api/resolution/resolution";
import {
  listTemplate,
  getTemplate,
  addTemplate,
  delTemplate,
  updateTemplate,
  exportTemplate,
} from "@/api/template/template";

export default {
  name: "Template",
  data() {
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
      // 模板管理表格数据
      templateList: [],
      // 弹出层标题
      title: "",
      // 是否显示弹出层
      open: false,
      // 查询参数
      queryParams: {
        pageNum: 1,
        pageSize: 10,
        isAsc: "desc",
        orderByColumn: "template_id",
        templateId: undefined,
        templateName: undefined,
        resolution: undefined,
        templateColor: undefined,
        templateStatus: undefined,
        templateData: undefined,
      },
      t: undefined,
      // 列信息
      columns: [
        { key: 0, label: `主键`, visible: false },
        { key: 1, label: `主键`, visible: false },
        { key: 2, label: `模板名称`, visible: true },
        { key: 3, label: `价签分辨率`, visible: true },
        { key: 4, label: `价签颜色`, visible: true },
        { key: 5, label: `模板状态`, visible: true },
        { key: 6, label: `模板绘制数据`, visible: true },
        { key: 7, label: `预览图`, visible: true },
      ],
      // 表单参数
      form: {},
      // 表单校验
      rules: {
        templateId: [
          { required: true, message: "更新时间不能为空", trigger: "blur" },
        ],
        templateName: [
          { required: true, message: "模板名称不能为空", trigger: "blur" },
        ],
        resolution: [
          { required: true, message: "价签分辨率不能为空", trigger: "blur" },
        ],
        templateColor: [
          { required: true, message: "价签颜色不能为空", trigger: "blur" },
        ],
      },
      tagResolutionOptions: [],
      tagColorOptions: [],
      resolutionList: [],
      t: null,
      tc: null,
    };
  },
  created() {
    this.t = this.$t("模板模块");
    this.tc = this.$t("公共模块");
    this.getDicts("tag_color").then((response) => {
      this.tagColorOptions = response.data;
    });

    this.getDicts("tag_resolution").then((response) => {
      this.tagResolutionOptions = response.data;
    });
    this.getList();
    this.listResolution();
  },
  methods: {
    newSystem(row) {
      console.log(`${process.env.VUE_APP_NEW_SYSTEM}/${row.templateId}`);
      location.href = `${process.env.VUE_APP_NEW_SYSTEM}/${row.templateId}`;
    },
    /* 获取所有尺寸 */
    listResolution() {
      listResolution().then((res) => {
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
    // 价签分辨率（尺寸）字典翻译
    resolutionFormat(row) {
      return this.selectDictLabel(this.tagResolutionOptions, row.tagResolution);
    },
    // 价签颜色字典翻译
    tagColorFormat(row) {
      return this.selectDictLabel(this.tagColorOptions, row.tagColor);
    },
    updateTemplateData(scope) {
      const templateId = scope.templateId || this.ids;
      this.$router.push({
        path: "/core",
        query: { id: templateId },
      });
    },
    tableIndex(index) {
      let curPage = this.queryParams.pageNum; //单前页码，具体看组件取值
      let limitPage = this.queryParams.pageSize; //每页条数，具体是组件取值
      return index + 1 + (curPage - 1) * limitPage;
    },
    /** 查询模板管理列表 */
    getList() {
      this.loading = true;
      listTemplate(this.queryParams).then((response) => {
        this.templateList = response.rows.filter((item) => {
          // item.templateColor = this.tagColorFormat({
          //   tagColor: item.templateColor,
          // });
          item.resolution = this.resolutionFormat({
            tagResolution: item.resolution,
          });
          return item;
        });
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
        templateId: undefined,
        templateName: undefined,
        resolution: undefined,
        templateColor: undefined,
        templateStatus: "0",
        templateData: undefined,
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
      this.handleQuery();
    },
    // 多选框选中数据
    handleSelectionChange(selection) {
      this.ids = selection.map((item) => item.templateId);
      this.single = selection.length !== 1;
      this.multiple = !selection.length;
    },
    /** 新增按钮操作 */
    handleAdd() {
      this.reset();
      this.open = true;
      this.title = "添加模板管理";
    },
    /** 修改按钮操作 */
    handleUpdate(scope) {
      this.reset();
      const id = scope.templateId || this.ids;
      getTemplate(id).then((response) => {
        this.form = response.data;
        this.open = true;
        this.title = "修改模板管理";
      });
    },
    /** 提交按钮 */
    submitForm() {
      this.$refs["form"].validate((valid) => {
        if (valid) {
          if (this.form.templateId != null) {
            updateTemplate(this.form).then((response) => {
              this.msgSuccess(this.tc["修改成功"]);
              this.open = false;
              this.getList();
            });
          } else {
            addTemplate(this.form).then((response) => {
              this.msgSuccess(this.tc["新增成功"]);
              this.open = false;
              this.getList();
            });
          }
        }
      });
    },
    /** 删除按钮操作 */
    handleDelete(scope, col) {
      var ids = !scope.row ? this.ids : scope.row.templateId;
      this.$confirm(this.tc["是否确认删除"], this.tc["警告"], {
        confirmButtonText: this.t["确定"],
        cancelButtonText: this.t["取消"],
        type: "warning",
      })
        .then(function () {
          return delTemplate(ids);
        })
        .then(() => {
          this.getList();
          this.msgSuccess(this.tc["删除成功"]);
        });
    },
    /** 导出按钮操作 */
    handleExport() {
      const queryParams = this.queryParams;
      this.$confirm("是否确认导出所有模板管理数据项?", this.tc["警告"], {
        confirmButtonText: "确定",
        cancelButtonText: "取消",
        type: "warning",
      })
        .then(() => {
          this.exportLoading = true;
          return exportTemplate(queryParams);
        })
        .then((response) => {
          this.download(response.msg);
          this.exportLoading = false;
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
<style scoped>
* {
  white-space: nowrap;
}
</style>
