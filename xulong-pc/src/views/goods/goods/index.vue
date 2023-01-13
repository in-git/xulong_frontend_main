<template>
  <div class="app-container">
    <el-form
      :model="queryParams"
      ref="queryForm"
      :inline="true"
      v-show="showSearch"
      label-width="68px"
    >
      <el-form-item label="" prop="goodsName">
        <el-input
          v-model="queryParams.goodsName"
          placeholder="请输入商品名称"
          clearable
          size="small"
          @keyup.enter.native="handleQuery"
        />
      </el-form-item>
      <el-form-item label="" prop="barCode">
        <el-input
          v-model="queryParams.barCode"
          :placeholder="t['请输入条形码']"
          clearable
          size="small"
          @keyup.enter.native="handleQuery"
        />
      </el-form-item>
      <el-form-item label="" prop="salesUnit">
        <el-input
          v-model="queryParams.salesUnit"
          placeholder="请输入计价单位"
          clearable
          size="small"
          @keyup.enter.native="handleQuery"
        />
      </el-form-item>
      <el-form-item label="" prop="retailPrice">
        <el-input
          v-model="queryParams.retailPrice"
          placeholder="请输入零售价"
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
          >{{ tc["搜索"] }}
        </el-button>
        <el-button icon="el-icon-refresh" size="mini" @click="resetQuery"
          >{{ tc["重置"] }}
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
          v-hasPermi="['goods:goods:add']"
          >{{ tc["新增"] }}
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
          v-hasPermi="['goods:goods:edit']"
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
          v-hasPermi="['goods:goods:remove']"
          >{{ tc["删除"] }}
        </el-button>
      </el-col>
      <el-col :span="1.5">
        <el-button
          type="info"
          plain
          icon="el-icon-upload2"
          size="mini"
          @click="handleImport"
          v-hasPermi="['goods:goods:import']"
          >{{ tc["导入"] }}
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
          v-hasPermi="['goods:goods:export']"
          >{{ tc["导出"] }}
        </el-button>
      </el-col>
      <el-col :span="1.5">
        <el-button
          type="success"
          plain
          icon="el-icon-edit-outline"
          size="mini"
          @click="handlePrice"
          v-hasPermi="['goods:goods:batchChangePrice']"
          >{{ tc["批量改价"] }}</el-button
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
      :data="goodsList"
      @selection-change="handleSelectionChange"
    >
      <el-table-column type="selection" width="55" align="center" />
      <el-table-column type="index" :index="tableIndex" width="50" />
      <el-table-column
        :label="t['商品Id']"
        align="center"
        prop="goodsId"
        v-if="columns[0].visible"
      />
      <el-table-column
        :label="t['商品名称']"
        align="center"
        prop="goodsName"
        v-if="columns[1].visible"
      />
      <el-table-column
        :label="t['条形码']"
        align="center"
        prop="barCode"
        v-if="columns[2].visible"
      />
      <el-table-column
        :label="t['计价单位']"
        align="center"
        prop="salesUnit"
        v-if="columns[3].visible"
      />
      <el-table-column
        :label="t['零售价']"
        align="center"
        prop="retailPrice"
        v-if="columns[4].visible"
      />
      <el-table-column
        :label="t['会员价']"
        align="center"
        prop="memberPrice"
        v-if="columns[5].visible"
      />
      <el-table-column
        :label="t['促销价']"
        align="center"
        prop="salePrice"
        v-if="columns[6].visible"
      />
      <el-table-column
        :label="t['二维码URL']"
        align="center"
        prop="qrcodeUrl"
        v-if="columns[7].visible"
      />
      <el-table-column
        :label="t['刷新次数']"
        align="center"
        prop="refreshTimes"
        v-if="columns[8].visible"
      />
      <el-table-column
        :label="t['创建时间']"
        align="center"
        prop="createTime"
        width="180"
        v-if="columns[9].visible"
      >
        <template slot-scope="scope">
          <span>{{ parseTime(scope.row.createTime) }}</span>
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
            icon="el-icon-edit"
            @click="handleUpdate(scope.row)"
            v-hasPermi="['goods:goods:edit']"
            >{{ tc["修改"] }}</el-button
          >
          <el-button
            size="mini"
            type="text"
            icon="el-icon-delete"
            @click="handleDelete(scope.row)"
            v-hasPermi="['goods:goods:remove']"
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
    />

    <!-- 添加或修改商品信息对话框 -->
    <el-dialog :title="title" :visible.sync="open" width="600px" append-to-body>
      <el-form ref="form" :model="form" :rules="rules" label-width="85px">
        <el-form-item label="商品图片" prop="remark">
          <!-- <imageUpload v-model="form.goodsPhoto" /> -->
          <div class="upload text-center cursor-pointer flex flex-s">
            <input
              accept="image/png, image/jpeg, image/jpg"
              @change="fileChange"
              ref="file"
              type="file"
            />
            <div>
              <i class="el-icon-folder-add text-36" v-if="!form.goodsPhoto">
              </i>
              <img :src="form.goodsPhoto" alt="" v-else class="w-100"/>
            </div>
          </div>
        </el-form-item>

        <el-row>
          <el-col :span="12">
            <el-form-item label="商品名称" prop="goodsName">
              <el-input
                v-model="form.goodsName"
                placeholder="请输入商品名称"
                size="small"
              />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="条形码" prop="barCode">
              <el-input
                v-model="form.barCode"
                placeholder="请输入条形码"
                size="small"
              />
            </el-form-item>
          </el-col>
        </el-row>

        <el-row>
          <el-col :span="12">
            <el-form-item label="零售价" prop="retailPrice">
              <el-input
                v-model="form.retailPrice"
                placeholder="请输入零售价"
                size="small"
              />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="计价单位" prop="salesUnit">
              <el-input
                v-model="form.salesUnit"
                placeholder="请输入计价单位"
                size="small"
              />
            </el-form-item>
          </el-col>
        </el-row>

        <el-row>
          <el-col :span="12">
            <el-form-item label="会员价" prop="memberPrice">
              <el-input
                v-model="form.memberPrice"
                placeholder="请输入会员价"
                size="small"
              />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="促销价" prop="salePrice">
              <el-input
                v-model="form.salePrice"
                placeholder="请输入促销价"
                size="small"
              />
            </el-form-item>
          </el-col>
        </el-row>

        <el-form-item label="二维码URL" prop="qrcodeUrl">
          <el-input
            v-model="form.qrcodeUrl"
            placeholder="请输入二维码URL"
            size="small"
          />
        </el-form-item>

        <!-- 动态生成 v-if="item.status == '0'" -->
        <el-row v-for="(domain, index) in domains" :key="index">
          <el-col :span="12" v-for="(item, index) in domain" :key="index">
            <el-form-item
              :label="item.fieldName"
              :key="item.fieldCode"
              :prop="item.fieldCode"
            >
              <el-input
                v-model="item.value"
                :placeholder="'请输入' + item.fieldName"
                size="small"
              ></el-input>
            </el-form-item>
          </el-col>
        </el-row>
      </el-form>
      <div slot="footer" class="dialog-footer">
        <el-button type="primary" @click="submitForm">确 定</el-button>
        <el-button @click="cancel('f')">取 消</el-button>
      </div>
    </el-dialog>
    <!--导入商品信息-->
    <el-dialog
      :title="upload.title"
      :visible.sync="upload.open"
      width="400px"
      append-to-body
    >
      <el-upload
        ref="upload"
        :limit="1"
        accept=".xlsx, .xls"
        :headers="upload.headers"
        :action="
          upload.url +
          '?updateSupport=' +
          upload.updateSupport +
          '&utype=' +
          upload.utype
        "
        :disabled="upload.isUploading"
        :on-progress="handleFileUploadProgress"
        :on-success="handleFileSuccess"
        :auto-upload="false"
        drag
      >
        <i class="el-icon-upload"></i>
        <div class="el-upload__text">
          将文件拖到此处，或
          <em>点击上传</em>
        </div>
        <div class="el-upload__tip" slot="tip">
          <el-checkbox
            v-model="upload.updateSupport"
          />是否更新已经存在的商品数据
          <el-link type="info" style="font-size: 12px" @click="downTemplate"
            >下载模板</el-link
          >
        </div>
        <div class="el-upload__tip" style="color: red" slot="tip">
          提示：仅允许导入“xls”或“xlsx”格式文件！
        </div>
      </el-upload>
      <div slot="footer" class="dialog-footer">
        <el-button type="primary" @click="submitFileForm">确 定</el-button>
        <el-button @click="upload.open = false">取 消</el-button>
      </div>
    </el-dialog>
  </div>
</template>

<script>
import {
  listGoods,
  getGoods,
  delGoods,
  addGoods,
  updateGoods,
  exportGoods,
  downImportTemplate,
  downPriceTemplate,
  findGoodsExpandFields,
  verifyBarCode,
} from "@/api/goods/goods";
import { getToken } from "@/utils/auth";
import ImageUpload from "@/components/ImageUpload";
export default {
  name: "Goods",
  components: {
    ImageUpload,
  },
  data() {
    //条形码唯一校验
    let validateBarCode = (rule, value, callback) => {
      let goodsId = this.form.goodsId;
      let regExp = /^[0-9]*$/;
      if (regExp.test(value) === false) {
        return callback(new Error("条形码必须由数字组成"));
      }
      //查询字段代码是否重复
      verifyBarCode(goodsId, value).then((res) => {
        if (res.code == 200) {
          if (res.data) {
            callback("条形码已经存在");
          } else {
            callback();
          }
        } else {
          this.$notify.error({
            title: "失败",
            message: "条形码查询重复失败！",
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
      // 非单个禁用
      single: true,
      // 非多个禁用
      multiple: true,
      // 显示搜索条件
      showSearch: true,
      // 总条数
      total: 0,
      // 商品信息表格数据
      goodsList: [],
      // 弹出层标题
      title: "",
      // 是否显示弹出层
      open: false,
      openImport: false,
      openPrice: false,
      dialogImageUrl: "",
      dialogVisible: false,
      //图片
      fileList: [],
      // 查询参数
      queryParams: {
        pageNum: 1,
        pageSize: 10,
        isAsc: "desc",
        orderByColumn: "goods_id",
        goodsName: undefined,
        barCode: undefined,
        salesUnit: undefined,
        retailPrice: undefined,
        memberPrice: undefined,
      },
      //扩展信息
      domains: [],
      // 列信息
      columns: [
        { key: 0, label: `商品Id`, visible: false },
        { key: 1, label: `商品名称`, visible: true },
        { key: 2, label: `条形码`, visible: true },
        { key: 3, label: `计价单位`, visible: true },
        { key: 4, label: `零售价`, visible: true },
        { key: 5, label: `会员价`, visible: true },
        { key: 6, label: `促销价`, visible: true },
        { key: 7, label: `二维码URL`, visible: true },
        { key: 8, label: `刷新次数`, visible: true },
        { key: 9, label: `创建时间`, visible: true },
      ],
      // 表单参数
      form: {},
      // 表单校验
      rules: {
        goodsName: [
          { required: true, message: "商品名称不能为空", trigger: "blur" },
        ],
        barCode: [
          { required: true, message: "条形码不能为空", trigger: "blur" },
          { required: true, trigger: "blur", validator: validateBarCode },
        ],
        retailPrice: [
          { required: true, message: "零售价不能为空", trigger: "blur" },
          {
            pattern: /^[0-9][0-9]*([.][0-9]{1,2})?$/,
            message: "请输入正确的零售价",
            trigger: "blur",
          },
        ],
        memberPrice: [
          {
            pattern: /^[0-9][0-9]*([.][0-9]{1,2})?$/,
            message: "请输入正确的会员价",
            trigger: "blur",
          },
        ],
        salePrice: [
          {
            pattern: /^[0-9][0-9]*([.][0-9]{1,2})?$/,
            message: "请输入正确的促销价",
            trigger: "blur",
          },
        ],
      },
      upload: {
        // 是否显示弹出层
        open: false,
        // 弹出层标题
        title: "",
        // 导入数据类型 import:导入商品信息 price:批量改价
        utype: "",
        // 是否禁用上传
        isUploading: false,
        // 是否更新已经存在的用户数据
        updateSupport: 0,
        // 设置上传的请求头部
        headers: { Authorization: "Bearer " + getToken() },
        // 上传的地址
        url: process.env.VUE_APP_BASE_API + "/goods/goods/importGoods",
      },
      t: null, //当前页面内容
      tc: null, //公共内容
    };
  },
  created() {
    this.t = this.$t("商品信息");
    this.tc = this.$t("公共模块");
    this.getList();
  },
  methods: {
    /* 接收到文件 */
    fileChange() {
      var fileInput = this.$refs.file;
      var reader = new FileReader();
      reader.readAsDataURL(fileInput.files[0]);
      reader.onload = () => {
        this.form.goodsPhoto = reader.result;
        console.log(this.form.goodsPhoto);
      };
    },
    tableIndex(index) {
      let curPage = this.queryParams.pageNum; //单前页码，具体看组件取值
      let limitPage = this.queryParams.pageSize; //每页条数，具体是组件取值
      return index + 1 + (curPage - 1) * limitPage;
    },
    /** 查询商品信息列表 */
    getList() {
      this.loading = true;
      listGoods(this.queryParams).then((response) => {
        this.goodsList = response.rows;
        this.total = response.total;
        this.loading = false;
      });
    },
    /** 查询商品扩展字段*/
    findGoodsExpandFields() {
      findGoodsExpandFields().then((response) => {
        this.arrTrans(2, response.data);
      });
    },

    /**
     * 一维数组转换为二维数组
     * @param rows 每行显示个数
     * @param array 数组
     */
    arrTrans(rows, array) {
      let len = array.length;
      let lineNum = len % rows === 0 ? len / rows : Math.floor(len / rows + 1);
      let resArray = [];
      for (let i = 0; i < lineNum; i++) {
        // slice() 方法返回一个从开始到结束（不包括结束）选择的数组的一部分浅拷贝到一个新数组对象。且原始数组不会被修改。
        let temp = array.slice(i * rows, i * rows + rows);
        resArray.push(temp);
      }
      this.domains = resArray;
    },
    // 取消按钮
    cancel(flag) {
      if (flag == "f") {
        this.open = false;
        this.reset();
      } else if (flag == "i") {
        this.openImport = false;
      } else if (flag == "p") {
        this.openPrice = false;
      }
    },
    // 表单重置
    reset() {
      this.form = {
        goodsId: undefined,
        goodsName: undefined,
        barCode: undefined,
        salesUnit: undefined,
        retailPrice: undefined,
        memberPrice: undefined,
        salePrice: undefined,
        qrcodeUrl: undefined,
        refreshTimes: undefined,
        goodsPictures: undefined,
        expand: undefined,
        delFlag: undefined,
        createBy: undefined,
        createTime: undefined,
        updateBy: undefined,
        updateTime: undefined,
        goodsPhoto: undefined,
      };
      this.resetForm("form");
      this.fileList = [];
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
      this.ids = selection.map((item) => item.goodsId);
      this.single = selection.length !== 1;
      this.multiple = !selection.length;
    },
    /** 新增按钮操作 */
    handleAdd() {
      this.findGoodsExpandFields();
      // this.domains.forEach((item,index)=>{
      //   item.value = "";
      // });
      this.reset();
      this.open = true;
      this.title = "添加商品信息";
    },
    /** 修改按钮操作 */
    handleUpdate(row) {
      this.reset();
      const goodsId = row.goodsId || this.ids;
      getGoods(goodsId).then((response) => {
        this.arrTrans(2, response.data.expands);
        this.form = response.data;
        if (this.form.goodsPhoto) {
          this.fileList = [{ url: this.form.goodsPhoto }];
        }
        this.open = true;
        this.title = "修改商品信息";
      });
    },
    /** 提交按钮 */
    submitForm() {
      this.$refs["form"].validate((valid) => {
        if (valid) {
          // this.form.expands = this.domains;
          if (this.domains.length > 0) {
            this.form.expands = this.domains.reduce(function (a, b) {
              return a.concat(b);
            });
          }
          if (this.form.goodsId != null) {
            updateGoods(this.form).then((response) => {
              this.msgSuccess(this.tc["修改成功"]);
              this.open = false;
              this.getList();
            });
          } else {
            addGoods(this.form).then((response) => {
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
      const goodsIds = row.goodsId || this.ids;
      this.$confirm(this.tc["是否确认删除"], this.tc["警告"], {
        confirmButtonText: "确定",
        cancelButtonText: "取消",
        type: "warning",
      })
        .then(function () {
          return delGoods(goodsIds);
        })
        .then(() => {
          this.getList();
          this.msgSuccess(this.tc["删除成功"]);
        });
    },

    /** 导出按钮操作 */
    handleExport() {
      const queryParams = this.queryParams;
      const expandList = [];
      this.$confirm("是否确认导出所有商品信息数据项?", this.tc["警告"], {
        confirmButtonText: "确定",
        cancelButtonText: "取消",
        type: "warning",
      })
        .then(() => {
          this.exportLoading = true;
          return exportGoods(queryParams);
        })
        .then((response) => {
          this.download(response.msg);
          this.exportLoading = false;
        });
    },

    /** 文件类型 */
    beforeUpload(file) {
      let suffix = file.name.substring(file.name.lastIndexOf(".") + 1);
      if ("xls" != suffix && "xlsx" != suffix) {
        this.$message({
          message: "上传文件只能是 xls、xlsx格式!",
          type: "warning",
        });
        return false;
      }
      return true;
    },

    /** 导入商品信息 */
    handleImport() {
      // 弹出层标题
      this.upload.utype = "import";
      this.upload.title = "商品数据导入";
      this.upload.open = true;
    },

    /** 批量改价*/
    handlePrice() {
      this.upload.utype = "price";
      this.upload.title = "批量改价";
      this.upload.open = true;
    },

    // 文件上传中处理
    handleFileUploadProgress(event, file, fileList) {
      this.upload.isUploading = true;
    },

    // 文件上传成功处理
    handleFileSuccess(response, file, fileList) {
      this.upload.open = false;
      this.upload.isUploading = false;
      this.$refs.upload.clearFiles();
      this.$alert(response.msg, "导入结果", { dangerouslyUseHTMLString: true });
      this.getList();
    },

    /**下载导入模板 */
    downTemplate() {
      if (this.upload.utype == "import") {
        downImportTemplate().then((response) => {
          this.download(response.msg);
          this.exportLoading = false;
        });
      } else if (this.upload.utype == "price") {
        downPriceTemplate().then((response) => {
          this.download(response.msg);
          this.exportLoading = false;
        });
      }
    },

    submitFileForm() {
      this.$refs.upload.submit();
    },

    /**图片功能*/
    //图片预览
    handlePictureCardPreview(file) {
      this.dialogImageUrl = file.url;
      this.dialogVisible = true;
    },
    //添加文件、上传成功和上传失败时都会被调用
    handleUploaderChange(file) {
      //const isLt2M = file.size / 1024 < 64;
      const self = this;
      let reader = new FileReader();
      reader.readAsDataURL(file.raw);
      reader.onload = function (event) {
        let img_base64 = this.result;
        self.form.goodsPhoto = img_base64;
      };
    },

    //删除图片
    handleRemove(file, fileList) {
      this.fileList = [];
      this.form.goodsPhoto = "";
    },

    //文件超出个数限制时的钩子
    handleExceed(files, fileList) {
      this.$notify.warning({
        title: "提示",
        message: "商品图片只能上传一张",
        duration: 3000,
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
<style lang="scss" scoped>
/*a  upload */
.upload {
  width: 100px;
  height: 100px;
  border: 1px solid #eee;
  padding: 8px;
  position: relative;

  input[type="file"] {
    opacity: 0;
    position: absolute;
    width: 100%;
    height: 100%;
    top: 0;
    left: 0;
    z-index: 10;
    cursor: pointer;
  }
}
</style>
