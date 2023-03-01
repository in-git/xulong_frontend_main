import { getTemplate } from '@/api/service/template';
import { reactive } from 'vue';
export const templateInfoConfig = reactive({
    title: "",
    image: "",
    id: "",
    show: false,
    info: {} as any,
    showDropdown: false,
    loading: true,
})

export const setTemplateInfo = async (id: string) => {
    templateInfoConfig.show = true
    templateInfoConfig.loading = true
    var { data } = await getTemplate(id);

    templateInfoConfig.loading = false;
    templateInfoConfig.info = data;
    templateInfoConfig.image = data.imgSrc;
    templateInfoConfig.title = data.templateName;
}