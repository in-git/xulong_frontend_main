import BaseContainer from "@/views/core/components/base-container.vue";
import {
  delPriceTag,
  listPriceTag,
  updatePriceTag,
} from "@/api/priceTag/priceTag";
import Empty from "@/views/core/components/empty.vue";
import XText from "@/views/core/components/x-text.vue";
import Drag from "@/views/core/components/drag.vue";
import { listTemplate } from "@/api/template/template";
import { listGoods } from "@/api/goods/goods";
export default {
  mounted() {
    this.listPriceTag();
  },
  components: {
    BaseContainer,
    Empty,
    XText,
    Drag,
  },
  data() {
    return {
      keyword: "",
      /* 设备列表,核心 */
      devicedList: [],
      /* 查询参数 */
      queryParams: {
        pageNum: 1,
        pageSize: 60,
        status: undefined,
        totalPage: 0,
      },
      /* 鼠标右键 */
      menu: {
        x: 0,
        y: 0,
        show: false,
        list: [
          /* 打开绑定 */
          {
            text: "更多",
            action: () => {
              var item = this.devicedList.find((item) => {
                if (item.checked) return item;
              });
              this.openBindView(item);
            },
          },
          /* 删除某项 */
          {
            text: "删除",
            action: () => {
              this.deleteCheckedItems();
            },
          },
        ],
      },
      /* 绑定界面 */
      banding: {
        show: false,
        /* 双击赋予数据 */
        data: null,
      },
      /* 模板相关配置 */
      template: {
        loading: true,
        list: [],
        active: -1,
      },
      /* 商品数据列表 */
      goodsList: [],
      /* 显示商品列表 :
         unbinding:未绑定状态
         goods-table:商品列表模式
         preview-image:预览图形模式
         binded:已绑定
      */
      modeOfView: "",
      /* 已经选好的商品 */
      selectedGoods: "",
      filter: {
        show: false,
        /* 筛选列表 */
        list: [
          {
            text: "显示所有",
            action: () => {
              console.log("显示所有");
            },
          },
          {
            text: "未绑定商品",
            action: () => {},
          },
          {
            text: "已绑定商品",
            action: () => {},
          },
          {
            text: "在线价签",
            action: () => {},
          },
          {
            text: "离线价签",
            action: () => {},
          },
        ],
        /* 设置激活项 */
        active: 0,
        /* 按尺寸筛选列表 */
        sizeList: [],
      },
      isSelectAll: false,
    };
  },
  methods: {
    /* 执行筛选的条件 */
    execFilterAction(v, k) {
      this.filter.active = k;
      v.action();
    },
    /* 预览图模式 */
    showPreviewImage() {
      this.modeOfView = "preview-image";
    },
    /* 未绑定状态 */
    showUnbind() {
      this.modeOfView = "unbinding";
    },
    /* 未绑定状态 */
    showBind() {
      this.modeOfView = "binding";
    },
    /* 显示商品列表 */
    showGoodsTable() {
      this.listGoods();
      this.modeOfView = "goods-table";
    },
    /* 选择模板列表的某一项 */
    selectTemplate(v, k) {
      this.template.active = k;
    },
    /* 选择商品,绑定商品 */
    selectGoods(row) {
      this.selectedGoods = row;
      this.banding.data.goodsId = row.goodsId;
      updatePriceTag(this.banding.data).then((res) => {
        if (res.code === 200) {
          this.showBind();
          this.listPriceTag();
          if (this.banding.data) {
            this.banding.data.goodsName = row.goodsName;
          }
        }
      });
    },
    /* 上线 */
    online() {},
    /* 上一页 */
    prePage() {
      var { pageNum } = this.queryParams;
      if (pageNum > 0) {
        this.queryParams.pageNum--;
        this.listPriceTag();
      }
    },
    /* 下一页 */
    nextPage() {
      var { pageNum, totalPage } = this.queryParams;
      if (pageNum < totalPage) {
        this.queryParams.pageNum++;
        this.listPriceTag();
      }
    },
    /* 菜单的一些操作 */
    menuAction(item) {
      this.menu.show = false;
      item.action(item);
    },
    /* 选择某一个列表元素 */
    selectDevice(item) {
      item.checked = true;
    },
    /* 获取已经选中的元素 */
    getChecked() {
      return this.devicedList.filter((item) => {
        if (item.checked) {
          return item;
        }
      });
    },
    /* 查询商品列表 */
    listGoods() {
      listGoods().then((res) => {
        this.goodsList = [];
        this.goodsList = res.rows;
      });
    },
    /* 选择&反选 */
    toggleChecked(item) {
      item.checked = !item.checked;
    },
    /* 查询列表信息 */
    listPriceTag() {
      listPriceTag(this.queryParams).then((res) => {
        this.devicedList = [];
        for (let index = 0; index < res.rows.length; index++) {
          res.rows[index].checked = false;
          this.devicedList.push(res.rows[index]);
        }
        // this.devicedList = res.rows;
        this.queryParams.totalPage = Math.ceil(
          res.total / this.queryParams.pageSize
        );
      });
    },
    /* 获取所有模板 */
    getTemplate() {
      listTemplate().then((res) => {
        this.template.list = [];
        this.template.active = -1;
        this.template.list = res.rows;
      });
    },
    /* 鼠标右键 */
    itemContextmenu(item) {
      this.unSelectAll();
      item.checked = true;
      const { x, y } = window.event;
      window.event.preventDefault();
      this.menu.x = x;
      this.menu.y = y;
      this.menu.show = true;
    },
    /* 全选所有 */
    selectAll() {
      this.devicedList.forEach((item) => {
        item.checked = true;
      });
    },
    /* 反选所有 */
    unSelectAll() {
      this.devicedList.forEach((item) => {
        item.checked = false;
      });
    },
    invertSelection() {},
    /* 删除选中的元素 */
    deleteCheckedItems() {
      var checkedList = this.getChecked();
      this.$confirm(`将永久删除选中的${checkedList.length}项内容?`, "提示", {
        confirmButtonText: "确定",
        cancelButtonText: "取消",
        type: "warning",
      })
        .then(() => {
          let count = 0;
          checkedList.forEach((item) => {
            delPriceTag(item.tagId).then((res) => {
              if (res.code === 200) {
                count++;
              }
            });
            if (checkedList.length === count) {
              this.$message({
                type: "success",
                message: `成功删除${count}`,
              });
            }
          });

          this.listPriceTag();
        })
        .catch(() => {
          this.$message({
            type: "info",
            message: "已取消删除",
          });
        });
    },
    /*  关闭绑定页面*/
    closeBindingView() {
      this.banding.show = false;
      this.template.list = [];
    },
    closeFilter() {
      this.filter.show = false;
    },
    /*  */
    openBindView(item) {
      this.getTemplate();
      this.banding.show = true;
      this.banding.data = item;
      /* 当未绑定商品信息 */
      if (!this.banding.data.goodsId) {
        this.modeOfView = "unbinding";
      } else {
        /* 已经绑定商品信息 */
        this.modeOfView = "binding";
      }
    },
  },
  computed: {
    /*  */
    keymap() {
      return {
        delete: () => {
          this.deleteCheckedItems();
        },
        "ctrl+a": () => {
          this.selectAll();
        },
        ESC: () => {
          this.unSelectAll();
          this.closeBindingView();
          this.closeFilter();
        },
      };
    },
  },
};
