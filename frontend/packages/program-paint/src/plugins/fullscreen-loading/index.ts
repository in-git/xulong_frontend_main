import { ref } from 'vue';

export const fullscreenLoading = ref(false)

export const showFullscreenLoading = () => {
    fullscreenLoading.value = true;
    var flag = setTimeout(() => {
        fullscreenLoading.value = false
        clearTimeout(flag)
    }, 10000)
}

