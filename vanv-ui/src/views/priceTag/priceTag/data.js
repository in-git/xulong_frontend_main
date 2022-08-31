import {
    listPriceTag,
    getPriceTag,
    delPriceTag,
    addPriceTag,
    updatePriceTag,
    exportPriceTag,
    verifyTagCode,
    downImportTemplate,
    findGoods,
    tagGoodsUntie,
} from "@/api/priceTag/priceTag";
import drawCore from "../priceTemplate/drawing-board/core/draw-core.vue"
import { listTemplate, getTemplate } from "@/api/template/template";
import ImageUpload from "@/components/ImageUpload";
import { getGoods } from "@/api/goods/goods";
import { getToken } from "@/utils/auth";
// import VueQr from 'vue-qr/src/packages/vue-qr.vue'
import render from '../priceTemplate/mixin/render';

export default {
    name: "priceTag",
    components: {
        ImageUpload,
        drawCore,
        VueQr
    },
    mixins: [render],
    data() {
        //价签Id唯一校验
        let validateTagCode = (rule, value, callback) => {
            let tagId = this.form.tagId;
            let regExp = /^[A-Za-z0-9]+$/;
            if (regExp.test(value) === false) {
                return callback(new Error("价签ID必须为字母、数字、字母数字组合"));
            }
            //查询字段代码是否重复
            verifyTagCode(tagId, value).then((res) => {
                if (res.code == 200) {
                    if (res.data) {
                        callback("价签Id已经存在");
                    } else {
                        callback();
                    }
                } else {
                    this.$notify.error({
                        title: "失败",
                        message: "价签Id查询重复失败!",
                        duration: 2000,
                    });
                }
            });
        };
        return {
            currentTagResolution: "-1",
            qrConfig: {
                text: '',
                colorDark: '#000000',
                colorLight: '#ffffff',
                key: 0
            },
            templateActiveId: -1,
            // 更换修改
            updateMode: true,
            barcodeOptions: {
                width: 3,
                value: "",
            },
            // 模板列表
            templateList: undefined,
            listTemplateSizeTotal: 0,
            templateItemActive: -1,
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
            // 编辑、新增
            isEdit: true,
            // 显示搜索条件
            showSearch: true,
            // 总条数
            total: 0,
            // 价签管理表格数据
            priceTagList: [],
            // 弹出层标题
            title: "",
            // 是否显示弹出层
            open: false,
            // 价签状态字典
            statusOptions: [],
            // 价签颜色字典
            tagColorOptions: [],
            // 价签分辨率字典
            tagResolutionOptions: [],
            //商品信息
            goodsOptions: [],
            dialogImageUrl: "",
            dialogVisible: false,
            //图片
            fileList: [],
            // 查询参数
            queryParams: {
                pageNum: 1,
                pageSize: 10,
                isAsc: "desc",
                orderByColumn: "tag_id",
                tagCode: undefined,
                tagResolution: undefined,
                status: undefined,
            },
            // 列信息
            columns: [
                { key: 0, label: `价签Id`, visible: false },
                { key: 1, label: `价签ID`, visible: true }, //价签Code
                { key: 2, label: `商品名称`, visible: true },
                { key: 3, label: `MAC地址`, visible: true },
                { key: 4, label: `价签分辨率`, visible: true },
                { key: 5, label: `价签颜色`, visible: true },
                { key: 6, label: `绑定时间`, visible: true },
                { key: 7, label: `最近更新时间`, visible: true },
                { key: 8, label: `价签状态`, visible: true },
            ],
            // 表单参数
            form: {},
            // 表单校验
            rules: {
                tagCode: [
                    { required: true, message: "价签ID不能为空", trigger: "blur" },
                    { required: true, trigger: "blur", validator: validateTagCode },
                ],
                tagResolution: [
                    { required: true, message: "价签分辨率不能为空", trigger: "blur" },
                ],
                tagColor: [
                    { required: true, message: "价签颜色不能为空", trigger: "blur" },
                ],
            },
            upload: {
                // 是否显示弹出层
                open: false,
                // 弹出层标题
                title: "",
                // 是否禁用上传
                isUploading: false,
                // 是否更新已经存在的用户数据
                updateSupport: 0,
                // 设置上传的请求头部
                headers: { Authorization: "Bearer " + getToken() },
                // 上传的地址
                url: process.env.VUE_APP_BASE_API + "/priceTag/priceTag/importTags",
            },
            // 当前ID
            currentGoodsId: undefined,
        };
    },
    computed: {
        comProcess() {
            return {
                width: this.process + "%",
            };
        },
        comTemplateList() {
            return this.templateList.filter(item => {
                return item.templateResolution == this.currentTagResolution
            })
        }
    },
    created() {
        this.queryParams.status = this.$route.query && this.$route.query.status;
        this.getList();
        this.getDicts("online_status").then((response) => {
            this.statusOptions = response.data;
        });

        this.getDicts("tag_color").then((response) => {
            this.tagColorOptions = response.data;
        });

        this.getDicts("tag_resolution").then((response) => {
            this.tagResolutionOptions = response.data;
        });
        this.getListTemplate();
    },
    async mounted() {
        await this.$store.dispatch("template/tagResolution");
        await this.$store.dispatch("template/tagColor");
    },
    methods: {
        goto() {
            this.$router.push({
                path: '/price-template/price-template',
                query: {
                    templateId: this.form.templateId
                }
            })
        },
        // 获取模板列表
        getListTemplate(pageNum = 1) {
            this.loading = true;
            var queryParams = {
                pageNum,
                pageSize: 30,
                isAsc: "desc",
                orderByColumn: "template_id",
            };

            listTemplate(queryParams).then((response) => {
                this.templateList = response.rows;
                this.listTemplateSizeTotal = Math.ceil(
                    response.total / queryParams.pageSize
                );
                this.loading = false;
            });
        },

        // 选择&获取模板信息
        // 渲染
        async selectModal(v) {
            // 激活选项
            this.preivewLoading = true;
            this.templateActiveId = v.templateId;
            var goodsInfo = await getGoods(this.currentGoodsId);
            var templateInfo = await getTemplate(v.templateId);
            this.form.templateId = v.templateId;
            this.parseTemplateData(goodsInfo.data, templateInfo.data);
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
        // 价签状态字典翻译
        statusFormat(row) {
            return this.selectDictLabel(this.statusOptions, row.status);
        },
        // 价签分辨率（尺寸）字典翻译
        resolutionFormat(row) {
            return this.selectDictLabel(this.tagResolutionOptions, row.tagResolution);
        },
        // 价签颜色字典翻译
        tagColorFormat(row) {
            return this.selectDictLabel(this.tagColorOptions, row.tagColor);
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
                mac: undefined,
                tagResolution: undefined,
                tagColor: undefined,
                tagModel: undefined,
                bindingTime: undefined,
                lastUpdateTime: undefined,
                status: undefined,
                createBy: undefined,
                createTime: undefined,
                updateBy: undefined,
                updateTime: undefined,
                remark: undefined,
                tagPhoto: undefined,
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
            this.queryParams.status = null;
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
            this.isEdit = true;
            this.open = true;
            this.title = "添加价签管理";
        },
        /** 修改按钮操作 */
        handleUpdate(row) {
            this.reset();
            this.updateMode = true;
            this.isEdit = true;
            const tagId = row.tagId || this.ids;

            getPriceTag(tagId).then((response) => {
                this.form = response.data;
                this.open = true;
                this.title = "修改价签管理";
            });
        },
        /** 价签商品绑定 */
        handleGoodsBind(row) {
            this.updateMode = false;
            this.currentGoodsId = row.goodsId;
            //查询所有的商品
            findGoods().then((res) => {
                this.goodsOptions = [];
                this.goodsOptions = res.data;
            });
            this.reset();
            this.isEdit = false;
            this.currentTagResolution = row.tagResolution
            const tagId = row.tagId || this.ids;
            getPriceTag(tagId).then((response) => {
                this.form = response.data;
                this.open = true;
                this.title = "绑定商品";
                if (this.form.tagPhoto) {
                    this.fileList = [{ url: this.form.tagPhoto }];
                }
                if (response.data.goodsId) {
                    let goodsOptions = this.goodsOptions;
                    goodsOptions.push({
                        goodsId: response.data.goodsId,
                        goodsName: response.data.goodsName,
                    });
                    this.goodsOptions = goodsOptions;
                }
                /* 如果没绑定模板 */
                if (!this.form.templateId) {
                    this.preivewLoading = false
                }
                else {
                    this.selectModal({
                        templateId: this.form.templateId
                    })
                }
                /* ------------- */
            });
        },
        /**价签商品解绑*/
        handleGoodsUntie(row) {
            tagGoodsUntie(row.tagId).then((response) => {
                this.msgSuccess("解绑成功");
                this.getList();
            });
        },
        /** 提交按钮 */
        submitForm() {
            this.$refs["form"].validate((valid) => {
                if (valid) {
                    if (this.form.tagId != null) {
                        this.form.bindGoods = !this.isEdit;
                        var photoList = this.photoList.join("#");
                        if (photoList.length <= 0) {
                            this.$message.error("图片生成,稍等重试")
                            return
                        }
                        this.form.tagPhoto = photoList
                        updatePriceTag(this.form).then(() => {
                            this.msgSuccess(this.isEdit ? "修改成功" : "绑定成功");
                            this.open = false;
                            this.getList();
                        });
                    } else {
                        addPriceTag(this.form).then(() => {
                            this.msgSuccess("新增成功");
                            this.open = false;
                            this.getList();
                            this.rotateImage(false)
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

        /** 导入 */
        handleImport() {
            // 弹出层标题
            this.upload.utype = "import";
            this.upload.title = "批量新增价签";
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
            downImportTemplate().then((response) => {
                this.download(response.msg);
                this.exportLoading = false;
            });
        },

        submitFileForm() {
            this.$refs.upload.submit();
        },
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
                self.form.tagPhoto = img_base64;
            };
        },

        //删除图片
        handleRemove(file, fileList) {
            this.fileList = [];
            this.form.tagPhoto = "";
        },

        //文件超出个数限制时的钩子
        handleExceed(files, fileList) {
            this.$notify.warning({
                title: "提示",
                message: "价签模板只能上传一张",
                duration: 3000,
            });
        },

        //选择商品发生改变
        goodsChange(val) {
            this.currentGoodsId = val;
            this.form.goodsId = val;
        },
        // 滚动懒加载
        nextTemplateList() {
            var nextTemplateList = this.$refs.nextTemplateList;
            var maxHeight = nextTemplateList.scrollHeight;
            var clientHeight = nextTemplateList.clientHeight;
            if (maxHeight - clientHeight === nextTemplateList.scrollTop) {
                console.log("到底了");
            }
        },
    },
};