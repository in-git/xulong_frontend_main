import { App, nextTick } from "vue";
export let focus = (app: App) => {
    app.directive('focus', {
        created(el: HTMLElement) {
            nextTick(() => {
                el.focus();
            })
        },
    })
}