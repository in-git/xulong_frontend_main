import ColorPicker from "../component/color-picker.vue";
import vBtn from "../component/v-btn.vue";
import { mapGetters } from "vuex";
import html2canvas from "html2canvas";
import renderMixins, { renderGenerateImage } from "../mixin/render";
import {
    clearTemplateJSON,
    setStageConfig,
    setTemplateJSON,
} from "../mixin/store.utils";

import {
    addTemplate,
    getTemplate,
    updateTemplate,
} from "@/api/template/template";
import { number } from "echarts/lib/export";
import { removeDashBorder } from "../mixin/dom";

export default {
    destroyed() {
        console.log("destory");
    },
    async mounted() {
        console.log("run");
        this.$forceUpdate();
        await this.$store.dispatch("template/tagResolution");
        await this.$store.dispatch("template/tagColor");

        this.colorList = this.tagColor.list;
        this.sizeList = this.resolution.list;

        var templateId = this.$route.query.templateId;
        this.checkTemplateId(templateId);
        /* 加载方式 */
        if (!this.isLoadFromServer) {
            /* 从服务器加载 */
            clearTemplateJSON.call(this);
            this.loadTemplateData(templateId);
        } else {
            /* 从本地加载 */
            var { sizeDictValue, colorDictValue, templateName } = this.stageConfig;
            this.getResolutionByValue(sizeDictValue);
            this.getTagColorByValue(colorDictValue);
            this.template.sizeValue = sizeDictValue;
            this.template.colorValue = colorDictValue;
            this.template.templateName = templateName;
            setStageConfig.call(this, {
                width: this.resolution.width,
                height: this.resolution.height,
                sizeDictValue,
                colorDictValue,
            });
        }
    },
    data() {
        return {
            isFinished: false,
            /* 颜色列表 */
            colorList: [],
            /* 选择尺寸列表 */
            sizeList: [],
            /* 是否显示提交对话框 */
            dialogVisible: false,
            /* 模板信息 */
            template: {
                templateName: "",
                sizeValue: "",
                colorValue: "",
                templateData: {},
            },
            /* 是否从服务器下载 */
            isLoadFromServer: false,
            /* 是否绑定了商品 */
            isBindGoods: number,
            templateId: undefined,
            /* 更新队列 */
            updateQueue: [],
            templateInfo: undefined,
            compeleteQueue: 0,
            /* 需要上传的模板数据 */
            updateTemplateData: {},
            /* 上传完成 */
            isCompelete: false,
            previewImageSrc: ""
        };
    },
    methods: {
        onPrivew() { },
        /* 检查是否有数据从服务器下载 */
        checkTemplateId(templateId) {
            this.isLoadFromServer = !templateId;
        },
        /* 从服务器渲染,渲染KJSON数据 */
        loadTemplateData(templateId) {

            getTemplate(templateId).then((res) => {
                var data = res.data;
                if (!data || !data.goodsVos) data.goodsVos = []
                this.updateQueue = data.goodsVos;
                this.templateInfo = data;
                this.getResolutionByValue(data.templateResolution);
                this.getTagColorByValue(data.templateColor);

                /*  */
                this.template.templateName = data.templateName;
                this.template.templateData = data.templateData;
                this.template.sizeValue = data.templateResolution;

                this.template.colorValue = data.templateColor;
                /*  */

                setStageConfig.call(this, {
                    width: this.resolution.width,
                    height: this.resolution.height,
                    sizeDictValue: data.templateResolution,
                    colorDictValue: data.templateColor,
                });

                setTemplateJSON.call(this, JSON.parse(data.templateData));
            });
        },
        preview() {
            const targetDom = document.querySelector("#html2canvas");
            html2canvas(targetDom, {
                scale: 1,
                dpi: 300,
                // dpi: getDPI() ,//设备像素比
            }).then(canvas => {
                this.previewImageSrc = canvas.toDataURL("image/png", 1);
            })
            this.dialogVisible = true;
        },
        /* 提交 */
        submit() {
            removeDashBorder.call(this);
            var item = {
                templateName: this.stageConfig.templateName,
                templateResolution: this.stageConfig.sizeDictValue,
                templateColor: this.stageConfig.colorDictValue,
                templateData: JSON.stringify(this.templateJSON),
                preview: this.previewImageSrc,
                tagPhoto: "",
            };
            addTemplate(item).then((res) => {
                if (res.code === 200) {
                    this.$message.success("添加成功");
                    this.dialogVisible = false;
                    this.$router.push({
                        path: "/price-template/template-manager",
                    });
                }
            });
        },
        // 批量更新
        async batchUpdate() {
            this.isFinished = true
            var item = {
                templateName: this.stageConfig.templateName,
                templateResolution: this.stageConfig.sizeDictValue,
                templateColor: this.stageConfig.colorDictValue,
                templateData: JSON.stringify(this.templateJSON),
                preview: this.previewImageSrc,
                tagPhoto: "",
            };
            this.updateTemplateData = {
                templateName: this.stageConfig.templateName,
                templateResolution: this.stageConfig.sizeDictValue,
                templateColor: this.stageConfig.colorDictValue,
                templateData: JSON.stringify(this.templateJSON),
                templateId: this.templateInfo.templateId,
                preview: this.previewImageSrc,
                tagPhotos: [],
            };
            /* updateQueue:更新队列,里面包含商品信息 */
            var templateData = this.templateJSON;
            setStageConfig.call(this, "scale", "1")
            this.rotateImage(true);
            if (this.updateQueue.length > 0) {
                for (const info of this.updateQueue) {
                    for (const key of templateData) {
                        /* 处理文本，图片，二维码等所有图形 */
                        await this[key.class](key, info);
                        this.jsonWidthData.push(key);
                    }
                    await new Promise(res => {
                        renderGenerateImage.call(this).then(canvas => {
                            var ctx = canvas.getContext("2d");
                            var redData = ctx.getImageData(0, 0, canvas.width, canvas.height);
                            var blackData = ctx.getImageData(0, 0, canvas.width, canvas.height);
                            this.filterBlack(canvas, blackData);
                            this.filterRed(canvas, redData);

                            var subTagPhotos = {
                                tagId: info.tagId, //价签Id
                                goodsId: info.goodsId, //商品Id
                                tagPhoto: "", //价签图片
                            };
                            subTagPhotos.tagPhoto = this.photoList.join("#");
                            this.updateTemplateData.tagPhotos.push(subTagPhotos)
                            this.photoList = []
                            this.compeleteQueue++;
                            if (this.compeleteQueue === this.updateQueue.length) {
                                this.isCompelete = true
                            }
                            res()
                        })
                    })
                }

            } else {
                var item = {
                    templateName: this.stageConfig.templateName,
                    templateResolution: this.stageConfig.sizeDictValue,
                    templateColor: this.stageConfig.colorDictValue,
                    templateData: JSON.stringify(this.templateJSON),
                    preview: this.previewImageSrc,
                    tagPhoto: this.previewImageSrc,
                };
                var res = await updateTemplate(item);
                if (res.code === 200) {
                    this.$message.success("更新模板成功");
                    this.$router.push({
                        path: "/price-template/template-manager",
                    });
                    this.dialogVisible = false;
                }
            }
        },
    },
    watch: {
        async isCompelete() {
            if (this.isCompelete) {
                var res = await updateTemplate(this.updateTemplateData);
                if (res.code === 200) {
                    this.$message.success("批量修改成功");
                    this.$router.push({
                        path: "/price-template/template-manager",
                    });
                    this.dialogVisible = false;
                }
            }

        },
        "template.sizeValue"(value) {
            /* then we could get the size of the left container */
            this.getResolutionByValue(value);
            setStageConfig.call(this, {
                width: parseInt(this.resolution.width),
                height: parseInt(this.resolution.height),
                sizeDictValue: this.template.sizeValue,
            });
        },
        "template.colorValue"(value) {
            this.getTagColorByValue(value);
            setStageConfig.call(this, {
                backgroundColor: this.tagColor.color,
                colorDictValue: this.template.colorValue,
            });
        },
        "template.templateName"(value) {
            setStageConfig.call(this, {
                templateName: value,
            });
        },

    },
    computed: {
        ...mapGetters(["templateJSON"]),
        comTemplateInfo() {
            var { templateName } = this.stageConfig;
            var { dictLabel: sizeText } = this.resolution
            var { dictLabel: colorText } = this.tagColor
            return [
                {
                    value: templateName,
                    text: "模板名称",
                },
                {
                    value: sizeText,
                    text: "模板尺寸",
                },
                {
                    value: colorText,
                    text: "模板颜色",
                }
            ]
        }
    },
    name: "PriceTemplateConfig",
    mixins: [renderMixins],
    components: { vBtn, ColorPicker },
};