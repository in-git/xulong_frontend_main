import { filterBoolean } from './../utils/utils';
import { App } from "vue";
import { getTextWidth } from '@/utils/canvas.utils';
export let tooltip = (app: App) => {
    app.directive('tooltip', {
        beforeMount(el: HTMLElement, binding) {
            const div = document.createElement("div")
            var { left, top, right, bottom } = binding.modifiers
            el.classList.add('v-tooltip-parent')
            div.innerText = binding.value

            if (left) {
                div.className = filterBoolean(left, "v-tips tooltip-left")
            }
            if (top) {
                div.className = filterBoolean(top, "v-tips tooltip-top")
            }
            if (right) {
                div.className = filterBoolean(right, "v-tips tooltip-right")
            }
            if (bottom) {
                div.className = filterBoolean(bottom, "v-tips tooltip-bottom")
            }
            el.append(div)
        },
    })

}

