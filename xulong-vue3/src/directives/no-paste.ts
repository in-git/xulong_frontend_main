import { allowPaste } from './../store/static/stage';
import { App, nextTick } from "vue";
export let noPaste = (app: App) => {
    app.directive('noPaste', {
        created(el: HTMLElement) {
            nextTick(() => {
                const focus = () => {
                    allowPaste.value = false
                }
                const blur = () => {
                    allowPaste.value = true
                    el.removeEventListener("focus", focus)
                    el.removeEventListener("blur", blur)
                }
                el.addEventListener("focus", focus)
                el.addEventListener("blur", blur)


            })
        },
    })
}