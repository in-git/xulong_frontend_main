<template>
    <div class="__conetextmenu__ p-2" :style="comStyle">
        <div class="text-muted">右键属性</div>
        <ul class="mt-2">
            <li class="text-grey px-2 py-2" v-for="(v, k) in 4" :key="k" :class="{ active: k === 0 }">
                <i class="el-icon-upload2 mr-3"></i>
                <span>置顶</span>
            </li>
        </ul>
    </div>
</template>

<script>
export default {
    props: {
        left: {
            type: Number,
            default: 0
        },
        top: {
            type: Number,
            default: 0
        },
        data: {
        }
    },
    computed: {
        comStyle() {
            return {
                left: `${this.left + 15}px`,
                top: `${this.top - 15}px`
            }
        }
    }
}
</script>

<style lang="scss" scoped>
.text-grey {
    color: rgb(54, 54, 54);
}

.__conetextmenu__ {
    position: fixed;
    top: 0;
    background-color: #f8f8f8d7;
    font-size: 12px;
    border-radius: 5px;
    width: 140px;
    backdrop-filter: blur(5px);
}

li {}

li:hover {
    background-color:lighten(#00B4D8 ,10%);
    color: white;
    border-radius: 5px;
    cursor: pointer;
}
</style>