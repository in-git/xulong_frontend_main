

/*
    使用方法
        1. 在 mounted 中调用：
            await this.$store.dispatch("template/tagResolution");
            await this.$store.dispatch("template/tagColor");
        2.
            this.getResolutionByValue(value)：根据value获取价签尺寸
            this.getColorByValue(value)：根据value获取价签颜色
        3.  获取list:resolution
*/
import { mapGetters } from "vuex";
import { tagColorMap } from '../basedata/baseconfig';
export default {
    computed: {
        ...mapGetters(["templateJSON", "active", "resolution", "tagColor","stageConfig"]),
    },
    methods: {
        getActive() {
            return this.templateJSON[this.active];
        },
        /* 根据 dictvalue 获取价签属性 */
        getResolutionByValue(value) {
            var setAttr = (key, value) => {
                this.$store.commit("template/setResolution", {
                    key, value
                })
            }
            this.resolution.list.forEach(item => {

                if (item.dictValue == value) {
                    var dictLabel = item.dictLabel;
                    var dictValue = item.dictValue
                    var reg = dictLabel.split("px")[0].match(/\d+/g);
                    var inch = dictLabel.split("px")[1];
                    var width = reg[0];
                    var height = reg[1];
                    setAttr("width", width);
                    setAttr("height", height);
                    setAttr("inch", inch);
                    setAttr("dictValue", dictValue);
                    setAttr("dictLabel", dictLabel);
                }
            })
        },
        /* 根据 dictvalue 获取价签颜色 */
        getTagColorByValue(value) {
            var setAttr = (key, value) => {
                this.$store.commit("template/setTagColor", {
                    key, value
                })
            }
            this.tagColor.list.forEach(item => {
                if (item.dictValue == value) {

                    var bgcolor = tagColorMap.find((colorItem) => {
                        if (item.dictLabel === colorItem.key) {
                            return colorItem
                        }
                    });
                    setAttr('color', bgcolor.value);
                    setAttr('dictValue', item.dictValue);
                    setAttr('dictLabel', item.dictLabel);
                    setAttr('remark', item.remark);
                }
            })
        },
    }
}