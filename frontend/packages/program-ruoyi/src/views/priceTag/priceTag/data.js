import {
  listPriceTag,
  getPriceTag,
  delPriceTag,
  addPriceTag,
  updatePriceTag,
  exportPriceTag,
  downloadTemplate
} from '@/api/priceTag/priceTag'
import XText from '@/views/core/components/x-text.vue'
import { listResolution } from '@/api/resolution/resolution'
import { listStation } from '@/api/station/station'
import { getToken } from '@/utils/auth'
import FileUpload from '@/components/FileUpload/index.vue'
export default {
  name: 'PriceTag',
  components: { XText, FileUpload },
  data() {
    return {
      statusList: {
        0: '加入队列',
        1: '待更新',
        2: '更新中',
        3: '已更新',
        4: '已过期'
      },
      /* 批量上传 */
      batchUpload: {
        title: '批量添加',
        show: false,
        // 是否显示弹出层
        open: false,
        // 导入数据类型 import:导入商品信息 price:批量改价
        utype: '',
        // 是否禁用上传
        isUploading: false,
        // 是否更新已经存在的用户数据
        updateSupport: 0,
        // 设置上传的请求头部
        headers: { Authorization: 'Bearer ' + getToken() },
        // 上传的地址
        url: process.env.VUE_APP_BASE_API + '/goods/goods/importGoods'
      },
      stationList: [],
      /* 开始值 */
      /* 批量新增模式 */
      isBatchMode: false,
      batchMode: {
        show: false,
        number: 0
      },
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
      title: '',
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
        isAsc: 'desc',
        orderByColumn: 'tag_id',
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
        stationId: undefined,
        fwVersion: undefined
      },
      // 列信息
      columns: [
        { key: 0, label: `价签Id`, visible: false },
        { key: 1, label: `价签编码`, visible: true },
        { key: 2, label: `商品Id`, visible: false },
        { key: 3, label: `模板Id`, visible: false },
        { key: 4, label: `MAC地址`, visible: false },
        { key: 5, label: `价签分辨率`, visible: true },
        { key: 6, label: `价签颜色`, visible: true },
        { key: 7, label: `绑定时间`, visible: false },
        { key: 8, label: `最近更新时间`, visible: true },
        { key: 9, label: `最后在线时间`, visible: false },
        { key: 10, label: `价签状态`, visible: true },
        { key: 11, label: `价签图片`, visible: true },
        { key: 12, label: `价签图片url`, visible: true },
        { key: 13, label: `剩余电量`, visible: true },
        { key: 14, label: `摄氏温度`, visible: true },
        { key: 15, label: `基站ID`, visible: true },
        { key: 16, label: `固件版本`, visible: false }
      ],
      // 表单参数
      form: {},
      // 表单校验
      rules: {
        tagCode: [
          { required: true, message: '价签编码不能为空', trigger: 'blur' }
        ],
        tagResolution: [
          { required: true, message: '价签分辨率不能为空', trigger: 'change' }
        ],
        tagColor: [
          { required: true, message: '价签颜色不能为空', trigger: 'blur' }
        ],
        stationId: [
          { required: true, message: '区域ID不能为空', trigger: 'blur' }
        ]
      },
      /* 价签尺寸列表 */
      resolutionList: [],
      /* 颜色列表 */
      colorList: [
        {
          value: '黑白',
          label: '黑白'
        },
        {
          value: '黑白红',
          label: '黑白红'
        },
        {
          value: '黑白黄',
          label: '黑白黄'
        }
      ],
      t: null,
      tc: null
    }
  },
  created() {
    this.t = this.$t('价签管理')
    this.tc = this.$t('公共模块')
    this.listResolution()
    this.getStationList()
    this.getList()
    this.getDicts('tag_color').then((response) => {
      this.tagColorOptions = response.data
    })
    this.getDicts('online_status').then((response) => {
      this.statusOptions = response.data
    })
  },
  methods: {
    downloadTemplate() {
      downloadTemplate({ type: 'import' }).then((res) => {
        this.download(res.msg)
      })
    },
    getStationList() {
      listStation().then((res) => {
        var rows = res.rows
        rows.filter((item) => {
          this.stationList.push({
            value: item.stationId,
            label: item.stationNum
          })
        })
      })
    },
    /* 批量更新 */
    addMoreTag() {
      var { number } = this.batchMode
      var arr = new Array(number).fill(0)
      var i = 0
      this.open = false
      var stop = setInterval(() => {
        if (i < arr.length) {
          var Decimal = require('decimal.js')
          var tagCode = new Decimal(this.form.tagCode).add(new Decimal(1))
          // this.form.tagCode++;
          this.$set(this.form, 'tagCode', tagCode.d.join(''))
          addPriceTag(this.form).then((res) => {
            if (res.code == 200) {
              arr[i] = true
            }
          })
          i++
        } else {
          this.getList()
          clearInterval(stop)
          this.msgSuccess(this.tc['新增成功'])
        }
      }, 50)
    },
    comSize(item) {
      var { resolutionHeight, resolutionWidth, resolutionDesc } = item
      return (
        resolutionHeight + 'x' + resolutionWidth + '(' + resolutionDesc + ')'
      )
    },
    /* 获取所有尺寸 */
    listResolution() {
      listResolution({}).then((res) => {
        /* 组装价签尺寸列表 */
        var rows = res.rows
        var { height, width, description } = res.rows[0]
        // this.form.tagResolution=res.rows[0]
        // height + "x" + width + "(" + description + ")"
        for (const key in rows) {
          var { resolutionId, height, width, description } = rows[key]
          var item = {
            value: resolutionId,
            label: height + 'x' + width + '(' + description + ')'
          }
          this.resolutionList.push(item)
        }
      })
    },
    tableIndex(index) {
      const curPage = this.queryParams.pageNum // 单前页码，具体看组件取值
      const limitPage = this.queryParams.pageSize // 每页条数，具体是组件取值
      return index + 1 + (curPage - 1) * limitPage
    },
    /** 查询价签管理列表 */
    getList() {
      this.loading = true
      listPriceTag(this.queryParams).then((response) => {
        this.priceTagList = response.rows
        this.total = response.total
        this.loading = false
      })
    },
    // 价签颜色字典翻译
    tagColorFormat(row, column) {
      return this.selectDictLabel(this.tagColorOptions, row.tagColor)
    },
    // 价签状态字典翻译
    statusFormat(row, column) {
      return this.selectDictLabel(this.statusOptions, row.status)
    },
    // 取消按钮
    cancel() {
      this.open = false
      this.reset()
    },
    // 表单重置
    reset() {
      this.form = {
        tagId: undefined,
        fwVersion: undefined,
        tagCode: undefined,
        goodsId: undefined,
        templateId: undefined,
        mac: undefined,
        tagResolution: undefined,
        tagColor: '黑白',
        stationId: undefined,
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
        bindMode: undefined,
        centigrade: undefined
      }
      this.eptResolutionList = []
      this.resetForm('form')
    },
    /** 搜索按钮操作 */
    handleQuery() {
      this.queryParams.pageNum = 1
      this.getList()
    },

    /** 重置按钮操作 */
    resetQuery() {
      this.resetForm('queryForm')
      this.handleQuery()
    },
    // 多选框选中数据
    handleSelectionChange(selection) {
      this.ids = selection.map((item) => item.tagId)
      this.single = selection.length !== 1
      this.multiple = !selection.length
    },
    /** 新增按钮操作 */
    handleAdd() {
      this.reset()
      this.open = true
      this.title = '添加价签管理'
    },
    /** 修改按钮操作 */
    handleUpdate(row) {
      this.reset()
      const tagId = row.tagId || this.ids
      getPriceTag(tagId).then((response) => {
        this.form = response.data
        this.eptResolutionList = response.data.eptResolutionList
        this.open = true
        this.title = '修改价签管理'
      })
    },
    /** 提交按钮 */
    submitForm() {
      this.$refs['form'].validate((valid) => {
        if (valid) {
          this.form.eptResolutionList = this.eptResolutionList
          if (this.form.tagId != null) {
            updatePriceTag(this.form).then((response) => {
              this.msgSuccess(this.tc['修改成功'])
              this.open = false
              this.getList()
            })
          } else {
            addPriceTag(this.form).then((response) => {
              this.msgSuccess(this.tc['新增成功'])
              this.open = false
              this.getList()
            })
          }
        }
      })
    },
    /** 删除按钮操作 */
    handleDelete(row) {
      const tagIds = row.tagId || this.ids
      this.$confirm(
        this.tc['是否确认删除'],
        this.tc['警告'],
        {
          confirmButtonText: '确定',
          cancelButtonText: '取消',
          type: 'warning'
        }
      )
        .then(function() {
          return delPriceTag(tagIds)
        })
        .then(() => {
          this.getList()
          this.msgSuccess(this.tc['删除成功'])
        })
    },
    /** resolution序号 */
    rowEptResolutionIndex({ row, rowIndex }) {
      row.index = rowIndex + 1
    },
    /** resolution添加按钮操作 */
    handleAddEptResolution() {
      const obj = {}
      obj.width = ''
      obj.height = ''
      obj.description = ''
      obj.dpi = ''
      obj.scale = ''
      this.eptResolutionList.push(obj)
    },
    /** resolution删除按钮操作 */
    handleDeleteEptResolution() {
      if (this.checkedEptResolution.length == 0) {
        this.$alert('请先选择要删除的resolution数据', '提示', {
          confirmButtonText: '确定'
        })
      } else {
        this.eptResolutionList.splice(
          this.checkedEptResolution[0].index - 1,
          1
        )
      }
    },
    /** 单选框选中数据 */
    handleEptResolutionSelectionChange(selection) {
      if (selection.length > 1) {
        this.$refs.eptResolution.clearSelection()
        this.$refs.eptResolution.toggleRowSelection(selection.pop())
      } else {
        this.checkedEptResolution = selection
      }
    },
    /** 导出按钮操作 */
    handleExport() {
      const queryParams = this.queryParams
      this.$confirm('是否确认导出所有价签管理数据项?', this.tc['警告'], {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      })
        .then(() => {
          this.exportLoading = true
          return exportPriceTag(queryParams)
        })
        .then((response) => {
          this.download(response.msg)
          this.exportLoading = false
        })
    }
  },
  computed: {
    comColumns() {
      return this.columns.filter((item) => {
        item.label = this.t[item.label]
        return item
      })
    }
  }
}
