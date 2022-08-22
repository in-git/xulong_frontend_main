import { mapGetters } from "vuex";

export default {
    computed:{
        ...mapGetters(["activeId"])
    },
    methods: {
        /* 字体样式 */
        textStyle(config) {
            var { scale } = this.stageConfig;
            var { fontSize, fontFamily, bold, wrap, textColor, bgcolor, decoration } = config
            var scale = fontSize > 12 ? 1 : fontSize / 12;

            return {
                fontSize: `${fontSize}px`,
                fontFamily: fontFamily,
                fontWeight: bold,
                transform: `scale(${scale})`,
                flexWrap: wrap,
                whiteSpace: wrap,
                color: textColor,
                backgroundColor: bgcolor,
                textDecoration: decoration,
            }
        },
        /* 矩形样式 */
        rectStyle(config) {
            var { bgcolor, borderWidth,
                borderStyle,
                borderColor, borderRadius} = config;
            return {
                borderColor,
                borderStyle,
                borderWidth: borderWidth + "px",
                backgroundColor: bgcolor,
                borderRadius: borderRadius + "px",

            }
        },
        /* 图标样式 */
        iconStyle(config) {
            return {
                fontSize: config.fontSize + 'px',
                color: config.color,
                backgroundColor: config.bgcolor,
            }
        },
        line(config) {
            var{width,height,bgcolor} = config
            return {
                width: width + 'px',
                height: height + 'px',
                backgroundColor:bgcolor
            }
        }
    }
}