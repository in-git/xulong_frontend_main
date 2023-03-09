import { addEvent } from "@/utils/dom";
import { App } from "vue";


/*
<button v-clickoutside="clickoutside">点击</button>
 clickoutside(){
 }
*/
export let clickoutside = (app: App) => {
    app.directive('clickoutside', {
        beforeMount(el, binding) {
            addEvent(document, "click", (e: MouseEvent) => {
                if (!el.contains(e.target)) {
                    binding.value()
                }
            })
        },
        unmounted() {
            document.removeEventListener('click', () => { })
        }
    })
}