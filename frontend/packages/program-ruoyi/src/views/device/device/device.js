import BaseContainer from '@/views/core/components/base-container.vue'
import {
  clickTplPreviewWithGoods,
  delPriceTag,
  downloadTemplate,
  listPriceTag,
  saveAndSend,
  updatePriceTag
} from '@/api/priceTag/priceTag'
import Empty from '@/views/core/components/empty.vue'
import XText from '@/views/core/components/x-text.vue'
import Drag from '@/views/core/components/drag.vue'
import { listTemplate } from '@/api/template/template'
import { listGoods } from '@/api/goods/goods'
import { listResolution } from '@/api/resolution/resolution'
import { copyText } from '@/utils'
import { mapGetters } from 'vuex'
import { getToken } from '@/utils/auth'
import { light } from '../../../api/priceTag/priceTag'
export default {
  mounted() {
    this.listPriceTag()
    this.listResolution()
    this.scrollToBottom()
    var isFirstLogin = localStorage.getItem('persistence')
    if (!isFirstLogin) {
      this.help.show = true
      localStorage.setItem('persistence', true)
    }
  },
  components: {
    BaseContainer,
    Empty,
    XText,
    Drag
  },
  created() {
    this.t = this.$t('绑定下发')
    this.tc = this.$t('公共模块')
  },
  data() {
    return {
      updateDialog: false,
      t: null,
      tc: null,

      /* 选中的元素列表, */
      selectList: [],
      help: {
        /* 通过按钮控制帮助信息的显示 */
        show: false,
        /* 判断是否为第一次,是:显示,不是:关闭 */
        persistence: true
      },
      /* 更新设备 */
      updateDevice: false,
      /* 批量绑定 */
      batchBinding: {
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
      light: {
        show: false,
        times: 1,
        color: 0,
        list: [] /* 闪灯接口 */,
        tagCode: ''
      },
      colorList: [
        {
          value: 0,
          label: '蓝色'
        },
        {
          value: 1,
          label: '红色'
        }
      ],
      /* 搜索的关键字 */
      tagCode: '',
      /* 设备列表,核心 */
      devicedList: [],
      /* 查询参数 */
      queryParams: {
        pageNum: 1,
        pageSize: 40,
        status: undefined,
        /* 总页数,本地计算所得 */
        totalPage: 0,
        /* 总条数 */
        total: -0,
        orderByColumn: 'tag_code',
        isAsc: 'asc'
      },
      /* 鼠标右键 */
      menu: {
        x: 0,
        y: 0,
        show: false,
        list: [
          /* 打开绑定 */
          {
            text: '升级硬件',
            action: () => {
              this.updateDialog = true
            }
          },
          /* 打开绑定 */
          {
            text: '解绑商品',
            action: () => {
              this.unbindGoods()
            }
          },
          {
            text: '解绑模板',
            action: () => {
              this.unbindTemplate()
            }
          },
          {
            text: '绑定',
            action: () => {
              var item = this.devicedList.find((item) => {
                if (item.checked) return item
              })
              this.openBindView(item)
            }
          },
          /* 删除某项 */
          {
            text: '删除',
            action: () => {
              this.deleteCheckedItems()
            }
          }
        ],
        /* 菜单临时寄存数据 */
        tempData: null
      },
      /* 绑定界面 */
      binding: {
        show: false,
        /* 双击赋予数据 */
        data: null,
        /* 预览图 */
        preview: '',
        imageLoading: true,
        goods: {
          total: 0,
          pageSize: 10,
          pageNum: 1
        }
      },
      /* 模板相关配置 */
      template: {
        loading: true,
        list: [],
        /* 当前选中的模板ID ,也用于激活模板列表 */
        templateId: ''
      },
      /* 商品数据列表 */
      goodsList: [],
      /* 显示商品列表 :
         unbinding:未绑定状态
         goods-table:商品列表模式
         preview-image:预览图形模式
         binded:已绑定
      */
      modeOfView: '',
      /* 已经选好的商品 */
      selectedGoods: '',
      filter: {
        show: false,
        /* 筛选列表 */
        list: [
          {
            text: '显示所有',
            action: () => {
              this.fadeList = this.devicedList
            }
          },
          {
            text: '未绑定商品',
            action: () => {
              this.fadeList = this.devicedList
              this.fadeList = this.fadeList.filter((item) => {
                return !item.goodsId
              })
            }
          },
          {
            text: '已绑定商品',
            action: () => {
              this.fadeList = this.devicedList
              this.fadeList = this.fadeList.filter((item) => {
                return !!item.goodsId
              })
            }
          },
          {
            text: '在线价签',
            action: () => {
              this.fadeList = this.devicedList
              this.fadeList = this.fadeList.filter((item) => {
                return item.status == 0
              })
            }
          },
          {
            text: '离线价签',
            action: () => {
              this.fadeList = this.devicedList
              this.fadeList = this.fadeList.filter((item) => {
                return item.status == 1
              })
            }
          }
        ],
        /* 设置激活项 */
        active: 0,
        /* 按尺寸筛选列表 */
        sizeList: []
      },
      /* 是否全选 */
      isSelectAll: false,
      /* 伪列表,用于条件过滤 */
      fadeList: [],
      /* 价签尺寸列表 */
      resolutionList: [],
      currentResolutionIndex: -1
    }
  },
  methods: {
    showUpdateDialog(item) {
      this.updateDialog = true
    },
    // 加载所有
    loadAll() {
      var total = this.queryParams.total
      this.queryParams.pageSize = total
      this.devicedList = []
      this.listPriceTag()
      this.$message.success('成功加载所有价签')
    },
    /* 双击快速下发，跳过预览 */
    fastSendSave(v) {
      this.binding.data.templateId = v.templateId
      this.saveAndSend()
    },
    /* 升级硬件 */
    upgrade() {
      downloadTemplate({ type: 'bind' }).then((res) => {
        this.download(res.msg)
      })
    },
    /* 批量下发 */
    downloadBindedTemplate() {
      downloadTemplate({ type: 'bind' }).then((res) => {
        this.download(res.msg)
      })
    },
    /* 发送闪灯信号 */
    sendLightSign() {
      this.light.show = false
      var { times, color, tagCode } = this.light
      light({ times, color, tagCode }).then(res => {
        if (res.code === 200) {
          this.$message.success(res.msg)
        }
      })
    },
    lightShow(v) {
      this.light.show = true
      this.light.tagCode = v.tagCode
    },
    /* 复制文本 */
    copy(text) {
      copyText(text)
      this.$message.success('已复制价签ID')
    },
    /* 搜索价签根据ID */
    search() {
      this.queryParams.tagCode = this.tagCode
      this.devicedList = []
      this.listPriceTag(this.queryParams)
    },
    /* 解绑商品 */
    unbindGoods() {
      this.menu.tempData.goodsId = null
      updatePriceTag(this.menu.tempData).then((res) => {
        if (res.code === 200) {
          this.$message.success('成功解绑商品')
        }
      })
    },
    /* 解绑模板 */
    unbindTemplate() {
      this.menu.tempData.templateId = null
      this.menu.tempData.imgSrc = null
      updatePriceTag(this.menu.tempData).then((res) => {
        if (res.code === 200) {
          this.$message.success('成功解绑模板')
        }
      })
    },
    // 刷新价签
    refresh() {
      this.devicedList = []
      this.resetParams()
      this.listPriceTag()
      this.$message.info('已经刷新价签')
    },
    /* 滚动到底部触发翻页 */
    scrollToBottom() {
      window.addEventListener('scroll', (e) => {
        const scrollTop = e.target.scrollTop
        const clientHeight = e.target.clientHeight
        const scrollHeight = e.target.scrollHeight
        if (scrollTop + clientHeight === scrollHeight) {
          this.nextPage()
        }
      }, true)
    },
    /* 根据价签尺寸筛选 */
    filterBySize(item, k) {
      this.fadeList = this.devicedList
      this.currentResolutionIndex = k
      this.fadeList = this.fadeList.filter((e) => {
        return e.resolutionDesc === item.description
      })
    },
    /* 路由跳转 */
    router(path) {
      this.$router.push(path)
    },
    /* 关闭筛选 */
    closeFilter() {
      this.filter.show = false
    },
    /* 显示过滤条件 */
    showFilter() {
      this.filter.show = !this.filter.show
    },
    /* 获取尺寸列表 */
    listResolution() {
      listResolution().then((res) => {
        this.resolutionList = res.rows
      })
    },
    /* 尺寸显示 */
    comResolution(v) {
      var { resolutionDesc, resolutionHeight, resolutionWidth } = v
      return (
        resolutionHeight + 'x' + resolutionWidth + '(' + resolutionDesc + ')'
      )
    },
    /* 前往编辑模板 */
    editTemplate(item) {
      this.$router.push({
        path: '/core',
        query: {
          id: item.templateId
        }
      })
    },
    /* 执行筛选的条件 */
    execFilterAction(v, k) {
      this.filter.active = k
      v.action()
      this.closeFilter()
    },
    /* 预览图模式 */
    showPreviewImage() {
      this.modeOfView = 'preview-image'
    },
    /* 未绑定状态 */
    showUnbind() {
      this.modeOfView = 'unbinding'
    },
    /* 未绑定状态 */
    showBinding() {
      this.modeOfView = 'binding'
    },
    /* 显示商品列表 */
    showGoodsTable() {
      this.listGoods()
      this.modeOfView = 'goods-table'
    },
    /* 选择模板列表的某一项 */
    clickTplPreviewWithGoods(v) {
      this.binding.data.templateId = v.templateId
      this.binding.imageLoading = true
      this.binding.goods.pageNum=1
      clickTplPreviewWithGoods({
        templateId: v.templateId,
        goodsId: this.binding.data.goodsId
      }).then((res) => {
        this.showPreviewImage()
        this.binding.preview = res.data
        this.binding.data.imgSrc = res.data
      })
    },
    saveAndSend() {
      saveAndSend(this.binding.data)
      this.closeBindingView()
      this.$message.success('成功下发')
    },
    /* 选择商品,绑定商品 */
    selectGoods(row) {
      this.selectedGoods = row
      this.binding.goods.pageNum=1
      updatePriceTag(this.binding.data).then((res) => {
        if (res.code === 200) {
          this.showBinding()
          this.binding.data.goodsId = row.goodsId
          if (this.binding.data) {
            this.binding.data.goodsName = row.goodsName
          }
        }
      })
    },
    /* 上一页 */
    prePage() {
      var { pageNum } = this.queryParams
      if (pageNum > 0) {
        this.queryParams.pageNum--
        this.listPriceTag()
      }
    },
    /* 下一页 */
    nextPage() {
      var { pageNum, totalPage } = this.queryParams
      if (pageNum < totalPage) {
        this.queryParams.pageNum++
        this.listPriceTag()
      }
    },
    /* 菜单的一些操作 */
    menuAction(item) {
      this.menu.show = false
      item.action(item)
    },
    /* 选择某一个列表元素 */
    selectDevice(item) {
      item.checked = true
    },
    /* 获取已经选中的元素 */
    getChecked() {
      return this.devicedList.filter((item) => {
        if (item.checked) {
          return item
        }
      })
    },

    /* 上一页 */
    goodsPrevClick() {
      if (this.binding.goods.pageNum > 1) {
        this.binding.goods.pageNum--
        this.listGoods()
      }
    },
    /* 下一页 */
    goodsNextClick() {
      var maxPage = this.binding.goods.total / 10
      if (this.binding.goods.pageNum < maxPage) {
        this.binding.goods.pageNum++
        this.listGoods()
      }
    },
    /* 查询商品列表 */
    listGoods() {
      listGoods({
        pageSize: 10,
        pageNum: this.binding.goods.pageNum
      }).then((res) => {
        this.goodsList = []
        this.goodsList = res.rows
        this.binding.goods.total = res.total
      })
    },
    /* 检查所有的设备是否被全部选中 */
    checkedDeviceIsActive() {
      return this.devicedList.every((item) => {
        return item.checked
      })
    },
    /* 选择&反选 */
    toggleChecked(item) {
      item.checked = !item.checked
      this.isSelectAll = this.checkedDeviceIsActive()
    },
    /* 查询列表信息 */
    listPriceTag() {
      listPriceTag(this.queryParams).then((res) => {
        for (let index = 0; index < res.rows.length; index++) {
          res.rows[index].checked = false
          this.devicedList.push(res.rows[index])
        }
        this.fadeList = this.devicedList
        this.queryParams.total = res.total
        this.queryParams.totalPage = Math.ceil(
          res.total / this.queryParams.pageSize
        )
      })
    },
    /* 获取对应尺寸的模板 */
    listTemplate(item) {
      console.log(item);
      listTemplate({
        pageSize: 500,
        templateResolution: item.tagResolution
      }).then((res) => {
        this.template.list = []
        this.template.active = -1
        this.template.list = res.rows.filter((e) => {
          return (
            e.resolutionDesc === item.resolutionDesc &&
            item.resolutionHeight === e.resolutionHeight
            &&
            item.resolutionWidth === e.resolutionWidth
          )
        })
      })
    },
    /* 鼠标右键 */
    itemContextmenu(item, index) {
      this.unSelectAll()
      item.checked = true
      const { x, y } = window.event
      window.event.preventDefault()
      this.menu.show = true
      this.menu.tempData = item
      this.$nextTick(() => {
        /* 当菜单碰到屏幕边缘时,将菜单贴边 */
        const menu = this.$refs.menu
        var { height, width } = menu.getBoundingClientRect()
        const maxH = window.innerHeight
        const maxW = window.innerWidth
        if (y + height >= maxH) {
          this.menu.y = window.innerHeight - height
        } else {
          this.menu.y = y
        }
        if (x + width > maxW) {
          this.menu.x = window.innerWidth - width
        } else {
          this.menu.x = x
        }
      })
    },
    /* 全选所有 */
    selectAll() {
      this.fadeList.forEach((item) => {
        item.checked = true
      })
    },
    /* 反选所有 */
    unSelectAll() {
      this.fadeList.forEach((item) => {
        item.checked = false
      })
      this.isSelectAll = false
    },
    /* 切换选择状态 */
    invertSelection() {
      if (this.isSelectAll) {
        this.selectAll()
      } else {
        this.unSelectAll()
      }
    },
    resetParams() {
      this.queryParams = {
        pageNum: 1,
        pageSize: 40,
        status: undefined,
        /* 总页数,本地计算所得 */
        totalPage: 0,
        /* 总条数 */
        total: -0,
        orderByColumn: 'tag_code',
        isAsc: 'desc'
      }
    },
    /* 删除选中的元素 */
    deleteCheckedItems() {
      var checkedList = this.getChecked()
      this.$confirm(`将永久删除选中的${checkedList.length}项内容?`, '提示', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      })
        .then(() => {
          let count = 0
          checkedList.forEach((item) => {
            delPriceTag(item.tagId)
              .then((res) => {
                count++
                if (res.code === 200 && checkedList.length === count) {
                  this.$message({
                    type: 'success',
                    message: `成功删除`
                  })
                  this.devicedList = []
                  this.resetParams()
                  this.listPriceTag()
                }
              })
          })
        })
        .catch(() => {
          this.$message({
            type: 'info',
            message: '已取消删除'
          })
        })
    },
    /*  关闭绑定页面*/
    closeBindingView() {
      this.binding.show = false
      this.template.list = []
    },

    /* item:点击的价签 */
    openBindView(item) {
      this.listTemplate(item)
      this.binding.data = item
      this.binding.show = true
      this.binding.preview = ''
      this.binding.goods.pageNum=1
      /* 当未绑定商品信息 */
      if (!this.binding.data.goodsId) {
        this.showUnbind()
      } else if (!item.templateId) {
        /* 未绑定模板 */
        this.showBinding()
      } else if (item.imgSrc) {
        /* 已经绑定模板 */
        this.binding.preview = item.imgSrc
        this.showPreviewImage()
      }
    },
    /* 修改价签 */
    updatePriceTag() {
      this.binding.data.templateId = this.template.templateId
      updatePriceTag(this.binding.data).then((res) => {
        if (res.code === 200) {
          this.closeBindingView()
          this.$message.success('成功绑定')
        }
      })
    }
  },
  computed: {
    /*  */
    keymap() {
      return {
        /* 删除快捷键 */
        delete: () => {
          this.deleteCheckedItems()
        },
        /* 全选快捷键 */
        'ctrl+a': () => {
          this.isSelectAll = !this.isSelectAll
          this.invertSelection()
        },
        /* 取消快捷键 */
        ESC: () => {
          this.unSelectAll()
          this.closeBindingView()
          this.closeFilter()
        },
        F4: () => {
          this.refresh()
        }
      }
    },
    /* 主列表 */
    comDevicedList() {
      return this.fadeList
    },
    ...mapGetters(['process'])
  }
}
