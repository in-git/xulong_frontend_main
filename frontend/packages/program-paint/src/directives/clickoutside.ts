import { App } from "vue";


/*
<button v-clickoutside="clickoutside">点击</button>
 clickoutside(){
//    执行函数
 }
*/

export let clickoutside = (app: App) => {
    app.directive('clickoutside', {
        beforeMount(el, binding) {
            function click(e: MouseEvent) {
                if (!el.contains(e.target)) {
                    binding.value()
                }
            }
            document.addEventListener("click", click)
        }
    })
}