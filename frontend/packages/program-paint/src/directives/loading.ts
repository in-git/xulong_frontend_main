import { App } from "vue";

export let loading = (app: App) => {
    app.directive('loading', {
        beforeMount(el, binding) {
            var div = document.createElement('div')
            div.innerHTML = `
            <div class="v-loading">
                <span></span>
                <span></span>
                <span></span>
            </div>
            `
            el.$instance = div;
            binding.value && toggleLoading(el, binding);

            /* 超时自动关闭 */
            var timeout = setTimeout(() => {
                div.remove()
                clearTimeout(timeout);
            }, 10000);
        },
        updated(el, binding) {
            binding.oldValue !== binding.value && toggleLoading(el, binding);
        },
        unmounted(el, binding) {
            el.$domInserted && toggleLoading(el, { value: false, modifiers: binding.modifiers });
            el.$instance && (el.$instance = null);
        }
    })

    // 获取元素的相关CSS
    function getStyle(el: any, attr: any) {
        return el.currentStyle ? el.currentStyle[attr] : window.getComputedStyle(el, null)[attr];
    }

    // 控制loading的显示与隐藏
    function toggleLoading(el: any, binding: any) {
        if (binding.value) {
            insertDom(el, el.$instance, binding);
        } else {
            el.$instance.parentNode && el.$instance.parentNode.removeChild(el.$instance);
        }
    }

    // 插入loading Dom
    function insertDom(el: any, instance: any, binding: any) {
        // 给添加loading样式
        const styles: any = {
            position: 'absolute',
            top: 0,
            left: 0,
            right: 0,
            bottom: 0,
            'z-index': 1000,
            'background-color': 'white',
            display: 'flex',
            'justify-content': 'center',
            'align-items': 'center',
            'flex-direction': 'column'
        }
        Object.keys(styles).forEach(property => {
            instance.style[property] = styles[property];
        });
        // 给父级添加relative
        if (!['fixed', 'absolute', 'relative'].includes(getStyle(el, 'position'))) {
            el.style.position = 'relative';
        }
        // 插入dom
        el.appendChild(instance);
        // 表明dom已插入
        el.domInserted = true;
    }
}