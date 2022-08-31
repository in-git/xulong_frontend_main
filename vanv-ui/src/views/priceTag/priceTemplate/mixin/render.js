// import html2canvas from "html2canvas";
import JsBarcode from "jsbarcode";
import { mapGetters } from "vuex";
import storeMixin from "./store.mixin";
import { setStageConfig } from "./store.utils";
// import QRCode from "qrcodejs2";
import { downloadFile } from './dom';
import Axios from 'axios';
import { getBmpImage } from '@/api/priceTag/priceTag';
/*  ****************  */
/*  1.生成图片         */
/*  2.过滤图片像素     */
/*  3.将图片放入数组   */
/*  ****************  */
export function renderGenerateImage() {
    return new Promise((resolve, reject) => {
        const targetDom = document.getElementById("html2canvas");
        this.photoList = []
        html2canvas(targetDom, {
            useCORS: true,// 开启跨域配置
            scale: 1,
            dpi: 300,
        }).then(canvas => {
            resolve(canvas)
        })
    })
}
export default {
    computed: {
        ...mapGetters(["stageConfig"]),
    },
    data() {
        return {
            /* 带商品数据的JSON */
            jsonWidthData: [],
            /* 预览图 */
            previewImage: "",
            /* 生成图片的列表,共两张 */
            photoList: [],
            /* 预览图加载 */
            preivewLoading: true,
            /* 图片生成完毕 */
            finished: true,
            /* 渲染阈值 */
            thorttle: 180,
            /* 渲染文字的点 */
            textPoniter: [],
            redImage: "",
            blackImage: ""
        }
    },
    methods: {
        getImage() {
            getBmpImage(this.blackImage).then(res=>{
                console.log(res);
            })
        },
        rotateImage(flag) {
            const targetDom = document.getElementById("html2canvas");
            targetDom.style.transformOrigin = "center center"
            if (flag) {
                targetDom.style.transform = "rotate(270deg)"
            } else {
                targetDom.style.transform = "rotate(0)"
            }
        },
        /* 过滤成黑色 */
        filterBlack(canvas, sourceData) {
            var data = sourceData.data
            for (let i = 0; i < data.length; i += 4) {
                if (data[i] >= 220) {
                    data[i] = 255;
                    data[i + 1] = 255;
                    data[i + 2] = 255;
                }
                else if (data[i < this.thorttle] || data[i + 1] < this.thorttle || data[i + 2] < this.thorttle) {
                    data[i] = 0
                    data[i + 1] = 0
                    data[i + 2] = 0
                }
            }
            var ctx = canvas.getContext("2d");
            ctx.imageSmoothingEnabled = false
            ctx.putImageData(sourceData, 0, 0);
            var blackUrl = canvas.toDataURL("image/png", 1);
            this.photoList.push(blackUrl);
            // downloadFile("black.txt", blackUrl)
            this.blackImage = blackUrl
        },
        /* 过滤成红色 */
        filterRed(canvas, sourceData) {
            /* 去掉红色 */
            var data = sourceData.data
            for (let i = 0; i < data.length; i += 4) {
                if ((data[i] > 96 && data[i + 1] < 80 && data[i + 2] < 80)) {
                    data[i] = 255;
                } else {
                    data[i] = 255;
                    data[i + 1] = 255;
                    data[i + 2] = 255;
                }
            };

            var ctx = canvas.getContext("2d");
            ctx.putImageData(sourceData, 0, 0);
            var redImage = canvas.toDataURL("image/png", 1);
            // downloadFile("red.txt", redImage)
            this.photoList.push(redImage);
            this.redImage = redImage;
        },
        generateImageByTemplateData(templateJson, goodsInfo) {
            return new Promise(async res => {
                for (const key of templateJson) {
                    /* 处理文本，图片，二维码等所有图形 */
                    await this[key.class](key, goodsInfo);
                    this.jsonWidthData.push(key);
                }
                res()
            })
                /* 显示预览 */
                .then(() => {
                    this.$nextTick(() => {
                        renderGenerateImage.call(this).then(canvas => {
                            var url = canvas.toDataURL("image/png", 1);
                            this.previewImage = url;
                            this.preivewLoading = false
                            return new Promise(res => {
                                res()
                            })
                        })
                    })
                })
                /* 旋转图片并解析图形 */
                .then(res => {
                    this.rotateImage(true)
                    new Promise(async pres => {
                        for (const key of templateJson) {
                            /* 处理文本，图片，二维码等所有图形 */
                            await this[key.class](key, goodsInfo);
                            this.jsonWidthData.push(key);
                            pres()
                        }
                    })
                })
                /* 过滤红黑色 */
                .then(res => {
                    this.$nextTick(() => {
                        renderGenerateImage.call(this).then(canvas => {
                            var ctx = canvas.getContext("2d");
                            var redData = ctx.getImageData(0, 0, canvas.width, canvas.height);
                            var blackData = ctx.getImageData(0, 0, canvas.width, canvas.height);
                            this.filterBlack(canvas, blackData);
                            this.filterRed(canvas, redData);
                            this.rotateImage(false);
                        })
                    })
                })
        },
        parseTemplateData(goodsInfo, templateInfo) {
            var json = this.parseTemplate(templateInfo);
            if (!json) return
            this.generateImageByTemplateData(json, goodsInfo)
        },
        /* 解析模板 */
        parseCanvas(templateInfo) {
            this.jsonWidthData = [];

            this.getResolutionByValue(templateInfo.templateResolution);
            this.getTagColorByValue(templateInfo.templateColor);
            setStageConfig.call(this, {
                width: this.resolution.width,
                height: this.resolution.height,
                sizeDictValue: templateInfo.templateResolution,
                colorDictValue: templateInfo.templateColor,
            });
        },
        parseTemplate(templateInfo) {
            if (!templateInfo) {
                this.preivewLoading = false
                return
            }
            if (this.form.tagResolution != templateInfo.templateResolution) return
            this.parseCanvas(templateInfo)
            return JSON.parse(templateInfo.templateData);
        },

        /* 解析文字 */
        text(data, goodsInfo) {
            new Promise(res => {
                if (!!data.fieldCode) {
                    var { expands } = goodsInfo;
                    expands.forEach(item => {
                        if (item.fieldCode == data.fieldCode) {
                            goodsInfo[item.fieldCode] = item.value;
                        }
                    })
                    var text = goodsInfo[data.fieldCode];
                    var _text = data.text.replace(/\{\{.+\}\}/, text);
                    data.text = _text;
                    this.textPoniter.push({
                        x: data.x,
                        y: data.y,
                        width: data.width,
                        height: data.height,
                    })
                }
                res()
            })
        },
        /* 解析图片:本地图片，商品图片 */
        image(data, goodsInfo) {
            return new Promise(res => {
                const DEFAULT_IMAGE = "epts"
                if (data.mode === 'goodsImage' && !!goodsInfo.goodsPhoto) {
                    data.src = goodsInfo.goodsPhoto;
                } else if (data.src.includes(DEFAULT_IMAGE)) {
                    /* 如果是默认图片 */
                    data.src = "";
                }
                res()
            })
        },
        /* 条形码解析 */
        barcode(data, goodsInfo) {
            data.barcodeConfig.bartext = ""
            data.barcodeConfig.bartext = goodsInfo.barCode
            var barcode = document.querySelector("#renderBarcode");
            var { showText, bgcolor, lineColor, width, height } = data.barcodeConfig
            JsBarcode("#renderBarcode", goodsInfo.barCode, {
                width,
                height,
                displayValue: showText,
                background: bgcolor,
                lineColor: lineColor,
            });
            return new Promise(res => {
                barcode.onload = () => {
                    data.src = barcode.src
                    res()
                };
            })
        },
        /* 处理二维码 */
        qrcode(data, goodsInfo) {
            return new Promise(res => {
                var qrCodeUrl = this.$refs.qrCodeUrl;
                data.qrConfig.text = goodsInfo.qrcodeUrl;
                if (!qrCodeUrl) return
                new QRCode(qrCodeUrl, data.qrConfig);
                var image = qrCodeUrl.querySelector("img");
                image.onload = () => {
                    data.src = image.src
                    qrCodeUrl.innerHTML = "";
                    res()
                };
            })
        },
        rect() {
            return new Promise(res => {
                res()
            })
        },
        star() {
            return new Promise(res => {
                res()
            })
        },
        circle() {
            return new Promise(res => {
                res()
            })
        },
        heart() {
            return new Promise(res => {
                res()
            })
        },
        triangle() {
            return new Promise(res => {
                res()
            })
        },
        line() {
            return new Promise(res => {
                res()
            })
        },
    },
    mixins: [storeMixin],
}
