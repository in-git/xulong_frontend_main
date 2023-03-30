import {
  listStation,
  getStation,
  delStation,
  addStation,
  updateStation,
  exportStation,
  checkExist,
  getStationNews,
  cleanSendQueue,
} from "@/api/station/station";

import BindingVue from "./binding.vue";
export default {
  name: "Station",
  components: {
    BindingVue,
  },
  data() {
    let idExist = (_, value, callback) => {
      checkExist({ stationNum: value, stationId: this.form.stationId }).then(
        (res) => {
          if (res.data) {
            callback(new Error("基站id已存在!"));
          } else {
            callback();
          }
        }
      );
    };
    return {
      statusList: {
        0: "离线",
        1: "在线",
      },
      stationNum: "",
      isShowBinding: false,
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
        isAsc: "desc",
        orderByColumn: "station_id",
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
          { validator: idExist, trigger: "blur" },
        ],
        stationName: [
          { required: true, message: "基站名称不能为空", trigger: "blur" },
        ],
        stationIp: [
          { required: true, message: "基站IP不能为空", trigger: "blur" },
          {
            pattern:
              /^((2[0-4]\d|25[0-5]|[01]?\d\d?)\.){3}(2[0-4]\d|25[0-5]|[01]?\d\d?)$/,
            message: "ip地址有误",
            trigger: "blur",
          },
        ],
      },
      searching: false,
      searchTimes: 0,
      t: null,
      tc: null,
    };
  },
  created() {
    this.t = this.$t("基站管理");
    this.tc = this.$t("公共模块");
    this.queryParams.status = this.$route.query && this.$route.query.status;
    this.getList();
    this.getDicts("online_status").then((response) => {
      this.statusOptions = response.data;
    });
  },
  methods: {
    showBinding(row) {
      this.isShowBinding = true;
      this.stationNum = row.stationNum
    },
    closeBindingVue() {
      this.isShowBinding = false;
    },
    tableIndex(index) {
      let curPage = this.queryParams.pageNum; //单前页码，具体看组件取值
      let limitPage = this.queryParams.pageSize; //每页条数，具体是组件取值
      return index + 1 + (curPage - 1) * limitPage;
    },
    /** 查询基站管理列表 */
    getList() {
      this.loading = true;
      listStation(this.queryParams).then((response) => {
        this.stationList = response.rows;
        this.total = response.total;
        this.loading = false;
      });
    },
    // 状态字典翻译
    statusFormat(row, column) {
      console.log(this.statusOptions, row.status);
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
        mac: undefined,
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
      this.ids = selection.map((item) => item.stationId);
      this.single = selection.length !== 1;
      this.multiple = !selection.length;
    },
    /** 新增按钮操作 */
    handleAdd() {
      this.reset();
      this.listNewStation();
      this.open = true;
      this.title = "添加基站管理";
    },
    /** 修改按钮操作 */
    handleUpdate(row) {
      this.reset();
      const stationId = row.stationId || this.ids;
      getStation(stationId).then((response) => {
        this.form = response.data;
        this.open = true;
        this.title = "修改基站管理";
      });
    },
    /** 提交按钮 */
    submitForm() {
      this.$refs["form"].validate((valid) => {
        if (valid) {
          if (this.form.stationId != null) {
            updateStation(this.form).then((response) => {
              this.msgSuccess(this.tc["修改成功"]);
              this.open = false;
              this.getList();
            });
          } else {
            addStation(this.form).then((response) => {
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
      const stationIds = row.stationId || this.ids;
      this.$confirm(
        this.tc["是否确认删除"],
        this.tc["警告"],
        {
          confirmButtonText: "确定",
          cancelButtonText: "取消",
          type: "warning",
        }
      )
        .then(function () {
          return delStation(stationIds);
        })
        .then(() => {
          this.getList();
          this.msgSuccess(this.tc["删除成功"]);
        });
    },
    handleClean(row) {
      const stationIds = row.stationId || this.ids;
      this.$confirm("是否确认清空下发数据?", this.tc["警告"], {
        confirmButtonText: "确定",
        cancelButtonText: "取消",
        type: "warning",
      })
        .then(function () {
          return cleanSendQueue(stationIds);
        })
        .then(() => {
          this.getList();
          this.msgSuccess("清除数据成功");
        });
    },
    /** 导出按钮操作 */
    handleExport() {
      const queryParams = this.queryParams;
      this.$confirm(this.t["是否确认导出所有基站管理数据项?"], this.tc["警告"], {
        confirmButtonText: this.tc['确定'],
        cancelButtonText: this.tc['取消'],
        type: "warning",
      })
        .then(() => {
          this.exportLoading = true;
          return exportStation(queryParams);
        })
        .then((response) => {
          this.download(response.msg);
          this.exportLoading = false;
        });
    },
    handleCurrentChange(row) {
      this.form.stationNum = row.stationNum;
      this.form.stationIp = row.stationIp;
      this.form.mac = row.mac;
    },
    toSearch() {
      this.searching = true;
      this.searchTimes = 10;
      this.tableData = [];
      this.searchStation();
    },
    searchStation() {
      setTimeout(() => {
        if (this.searchTimes-- != 1) {
          this.tableData.push({
            stationNum: "1234" + this.searchTimes,
            stationIp: "192.168.1." + this.searchTimes,
            mac: "52145848" + this.searchTimes,
          });
          this.searchStation();
        } else {
          this.searching = false;
        }
      }, 1000);
    },
    listNewStation() {
      getStationNews().then((res) => {
        this.tableData = res.data;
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
