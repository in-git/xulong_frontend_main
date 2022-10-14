<template>
  <div class="app-container">
    <el-form :model="queryParams" ref="queryForm" :inline="true" v-show="showSearch" label-width="68px">
      <el-form-item label="宽度" prop="width">
        <el-input
          v-model="queryParams.width"
          placeholder="请输入宽度"
          clearable
          size="small"
          @keyup.enter.native="handleQuery"
        />
      </el-form-item>
      <el-form-item label="高度" prop="height">
        <el-input
          v-model="queryParams.height"
          placeholder="请输入高度"
          clearable
          size="small"
          @keyup.enter.native="handleQuery"
        />
      </el-form-item>
      <el-form-item label="价签DPI" prop="dpi">
        <el-input
          v-model="queryParams.dpi"
          placeholder="请输入价签DPI"
          clearable
          size="small"
          @keyup.enter.native="handleQuery"
        />
      </el-form-item>
      <el-form-item label="缩放尺寸" prop="scale">
        <el-input
          v-model="queryParams.scale"
          placeholder="请输入缩放尺寸"
          clearable
          size="small"
          @keyup.enter.native="handleQuery"
        />
      </el-form-item>
      <el-form-item label="是否需要翻转" prop="toRotate">
        <el-select v-model="queryParams.toRotate" placeholder="请选择是否需要翻转" clearable size="small">
          <el-option label="请选择字典生成" value="" />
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
          v-hasPermi="['resolution:resolution:add']"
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
          v-hasPermi="['resolution:resolution:edit']"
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
          v-hasPermi="['resolution:resolution:remove']"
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
          v-hasPermi="['resolution:resolution:export']"
        >导出</el-button>
      </el-col>
      <right-toolbar :showSearch.sync="showSearch" @queryTable="getList" :columns="columns"></right-toolbar>
    </el-row>

    <el-table v-loading="loading" :data="resolutionList" @selection-change="handleSelectionChange">
      <el-table-column type="selection" width="55" align="center" />
	  <el-table-column type="index" :index="tableIndex" width="50"/>
      <el-table-column label="主键" align="center" prop="resolutionId" v-if="columns[0].visible"/>
      <el-table-column label="宽度" align="center" prop="width" v-if="columns[1].visible"/>
      <el-table-column label="高度" align="center" prop="height" v-if="columns[2].visible"/>
      <el-table-column label="尺寸描述" align="center" prop="description" v-if="columns[3].visible"/>
      <el-table-column label="价签DPI" align="center" prop="dpi" v-if="columns[4].visible"/>
      <el-table-column label="缩放尺寸" align="center" prop="scale" v-if="columns[5].visible"/>
      <el-table-column label="是否需要翻转" align="center" prop="toRotate" v-if="columns[6].visible"/>
      <el-table-column label="操作" align="center" class-name="small-padding fixed-width">
        <template slot-scope="scope">
          <el-button
            size="mini"
            type="text"
            icon="el-icon-edit"
            @click="handleUpdate(scope.row)"
            v-hasPermi="['resolution:resolution:edit']"
          >修改</el-button>
          <el-button
            size="mini"
            type="text"
            icon="el-icon-delete"
            @click="handleDelete(scope.row)"
            v-hasPermi="['resolution:resolution:remove']"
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

    <!-- 添加或修改resolution对话框 -->
    <el-dialog :title="title" :visible.sync="open" width="500px" append-to-body>
      <el-form ref="form" :model="form" :rules="rules" label-width="80px">
        <el-form-item label="宽度" prop="width">
          <el-input v-model="form.width" placeholder="请输入宽度" />
        </el-form-item>
        <el-form-item label="高度" prop="height">
          <el-input v-model="form.height" placeholder="请输入高度" />
        </el-form-item>
        <el-form-item label="尺寸描述" prop="description">
          <el-input v-model="form.description" type="textarea" placeholder="请输入内容" />
        </el-form-item>
        <el-form-item label="价签DPI" prop="dpi">
          <el-input v-model="form.dpi" placeholder="请输入价签DPI" />
        </el-form-item>
        <el-form-item label="缩放尺寸" prop="scale">
          <el-input v-model="form.scale" placeholder="请输入缩放尺寸" />
        </el-form-item>
        <el-form-item label="是否需要翻转">
          <el-radio-group v-model="form.toRotate">
            <el-radio label="1">请选择字典生成</el-radio>
          </el-radio-group>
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
import { listResolution, getResolution, delResolution, addResolution, updateResolution, exportResolution } from "@/api/resolution/resolution";

export default {
  name: "Resolution",
  components: {
  },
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
      // resolution表格数据
      resolutionList: [],
      // 弹出层标题
      title: "",
      // 是否显示弹出层
      open: false,
      // 查询参数
      queryParams: {
        pageNum: 1,
        pageSize: 10,
          isAsc: 'desc',
          orderByColumn: 'resolution_id',
        width: undefined,
        height: undefined,
        description: undefined,
        dpi: undefined,
        scale: undefined,
        toRotate: undefined
      },
      // 列信息
      columns: [
        { key: 0, label: `主键`, visible: false },
        { key: 1, label: `宽度`, visible: true },
        { key: 2, label: `高度`, visible: true },
        { key: 3, label: `尺寸描述`, visible: true },
        { key: 4, label: `价签DPI`, visible: true },
        { key: 5, label: `缩放尺寸`, visible: true },
        { key: 6, label: `是否需要翻转`, visible: true }
      ],
      // 表单参数
      form: {},
      // 表单校验
      rules: {
        width: [
          { required: true, message: "宽度不能为空", trigger: "blur" }
        ],
        height: [
          { required: true, message: "高度不能为空", trigger: "blur" }
        ],
        scale: [
          { required: true, message: "缩放尺寸不能为空", trigger: "blur" }
        ],
        toRotate: [
          { required: true, message: "是否需要翻转不能为空", trigger: "blur" }
        ]
      }
    };
  },
  created() {
    this.getList();
  },
  methods: {
    tableIndex(index) {
        let curPage = this.queryParams.pageNum; //单前页码，具体看组件取值
        let limitPage = this.queryParams.pageSize; //每页条数，具体是组件取值
        return index + 1 + (curPage - 1) * limitPage;
    },
    /** 查询resolution列表 */
    getList() {
      this.loading = true;
      listResolution(this.queryParams).then(response => {
        this.resolutionList = response.rows;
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
        resolutionId: undefined,
        width: undefined,
        height: undefined,
        description: undefined,
        createBy: undefined,
        dpi: undefined,
        createTime: undefined,
        scale: undefined,
        updateBy: undefined,
        updateTime: undefined,
        toRotate: 0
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
      this.ids = selection.map(item => item.resolutionId)
      this.single = selection.length!==1
      this.multiple = !selection.length
    },
    /** 新增按钮操作 */
    handleAdd() {
      this.reset();
      this.open = true;
      this.title = "添加resolution";
    },
    /** 修改按钮操作 */
    handleUpdate(row) {
      this.reset();
      const resolutionId = row.resolutionId || this.ids
      getResolution(resolutionId).then(response => {
        this.form = response.data;
        this.open = true;
        this.title = "修改resolution";
      });
    },
    /** 提交按钮 */
    submitForm() {
      this.$refs["form"].validate(valid => {
        if (valid) {
          if (this.form.resolutionId != null) {
            updateResolution(this.form).then(response => {
              this.msgSuccess("修改成功");
              this.open = false;
              this.getList();
            });
          } else {
            addResolution(this.form).then(response => {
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
      const resolutionIds = row.resolutionId || this.ids;
      this.$confirm('是否确认删除resolution编号为"' + resolutionIds + '"的数据项?', "警告", {
          confirmButtonText: "确定",
          cancelButtonText: "取消",
          type: "warning"
        }).then(function() {
          return delResolution(resolutionIds);
        }).then(() => {
          this.getList();
          this.msgSuccess("删除成功");
        })
    },
    /** 导出按钮操作 */
    handleExport() {
      const queryParams = this.queryParams;
      this.$confirm('是否确认导出所有resolution数据项?', "警告", {
          confirmButtonText: "确定",
          cancelButtonText: "取消",
          type: "warning"
        }).then(() => {
          this.exportLoading = true;
          return exportResolution(queryParams);
        }).then(response => {
          this.download(response.msg);
          this.exportLoading = false;
        })
    }
  }
};
</script>
