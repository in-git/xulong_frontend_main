import { hideSelection, selectRect } from "../../mixin/base.event";
import { doubleClick } from "../../mixin/shape.event";
import { winKeydown, winContextmenu, winWheel } from "../../mixin/global.event";

import "../../component/vue-draggable-resizable.css"
import {
    addShape,
    setActive,
    clearTemplateJSON,
    setShapeInfo,
    setActiveObject,
    removeShapeByConfig,
    enlargement,
    setStageConfig,
} from "../../mixin/store.utils";
import { mapGetters } from 'vuex';
import { createStyle } from '../../mixin/dom';
import VueDraggableResizable from "../../component/vue-draggable-resizable.vue";
import shapeStyleMixin from "./shape.style.mixin";
import redoUndoMixin from "./redo.undo";
const redo = require("js-undo-redo");
import Contextmenu from "./contextmenu.vue";
export default {
    mixins: [shapeStyleMixin, redoUndoMixin],
    data() {
        return {
            /* 重置 */
            resetFlag: true,
            refresh: 0,
            rotate: false,
            scale: 1,
            contextmenuProps: {
                x: 0,
                y: 0,
                show: false,
                data: null
            },
            vLine: [],
            hLine: []
        };
    },
    props: {
        templateJSON: {
            type: Array,
            default: () => []
        },
        stageConfig: {
            type: Object,
        }
    },
    methods: {
        getRefLineParams(params) {
            const { vLine, hLine } = params
            this.vLine = vLine
            this.hLine = hLine
        },
        /* 鼠标右键 */
        contextmenu(value, k) {
            const event = window.event;
            this.contextmenuProps.x = event.x
            this.contextmenuProps.y = event.y
            this.contextmenuProps.show = true
            this.contextmenuProps.data = value
        },
        // 按下enter确定
        comfirmText(value) {
            value.editable = false
            this.$bus.$emit("shape-active", { text: value.text })
        },

        /* 激活触发 */
        onActivated(value, index) {
            var activeObject = this.templateJSON[index];
            setActive.call(this, index);
            /* 发送 */
            setActiveObject.call(this, activeObject);

        },
        /* 调整尺寸触发 */
        onResize: function (x, y, width, height) {
            setShapeInfo.call(this, "width", width)
            setShapeInfo.call(this, "height", height)
            this.$bus.$emit("shape-resize", {
                width, height
            });
        },
        /* 拖动触发 */
        onDrag: function (x, y) {
            setShapeInfo.call(this, "x", x)
            setShapeInfo.call(this, "y", y)
        },

        cancelDefault(event) {
            event.preventDefault();
        },
        /*          */
        /* dropdrop */
        /*          */
        drop() {
            var canvas = document.querySelector(".canvas");
            var info = canvas.getBoundingClientRect()
            var offsetX, offsetY;
            if (event.target !== canvas) {
                offsetX = event.x - info.left
                offsetY = event.y - info.top
            } else {
                offsetX = event.offsetX
                offsetY = event.offsetY
            }
            var config = JSON.parse(event.dataTransfer.getData("shape"));
            config.x = offsetX - config.width / 2;
            config.y = offsetY - config.height / 2;
            redo.execute(this.addShape, removeShapeByConfig.bind(this), config)
        },
        addShape(config) {
            config.id = new Date().getTime()
            config.z = this.templateJSON.length;
            setActive.call(this, this.templateJSON.length);
            addShape.call(this, JSON.parse(JSON.stringify(config)));
            this.cancelDefault(event);
            /* 发送 */
            setActiveObject.call(this, config);
        },
    },
    computed: {
        /* 全局配置样式 */
        comStageConfig() {
            this.refresh++;
            var { scale, offsetTop, offsetLeft } = this.stageConfig
            return {
                width: this.stageConfig.width + "px",
                height: this.stageConfig.height + "px",
                backgroundColor: 'white',
                transform: `translateZ(0) scale(${scale})`,
                left: offsetLeft + "px",
                top: offsetTop + "px",
            };
        },
        ...mapGetters(["activeObject", "active", "multipleSelect"]),
    },
    mounted() {
        createStyle(
            `
                .select-rect{
                    position: fixed;
                    border: 1px dashed #fff;
                }
                .select-area{
                    position: absolute;
                    border: 1px solid #00B4D8;
                    z-index:1000 !important;
                    border-radius: 3px;
                    // pointer-events: none;
                }
            `
        )

        /* 键盘按下 */
        winKeydown.call(this);
        /* 右键 */
        winContextmenu.call(this);
        winWheel.call(this);
        /* 双击事件 */
        doubleClick.call(this);

        this.$bus.$on("rotate", (flag = false) => {
            this.rotate = flag
        });
        selectRect.call(this);

        this.$bus.$on("addShape", (config) => {
            this.addShape(config.config)
        });
    },
    components: {
        VueDraggableResizable,
        Contextmenu
    },
    updated() {
        hideSelection()
    },
    destroyed() {
        hideSelection()
        // clearTemplateJSON.call(this);
        setStageConfig.call(this,"scale",1)
        this.$bus.$off("addShape");
        this.$bus.$off("rotate");
    }
};