import { getTemplate } from '@/api/service/template/template';
import { reactive } from 'vue';
export const templateInfoConfig = reactive({
    title: "",
    image: "",
    show: false,
    info: {} as any,
    showDropdown: false,
    desc: {} as any,
    loading: true,
})

export const setTemplateInfo = async (desc: any) => {
    templateInfoConfig.show = true
    templateInfoConfig.loading = true
    var { data } = await getTemplate(desc.templateId);

    templateInfoConfig.loading = false;
    templateInfoConfig.desc = desc;
    templateInfoConfig.info = data;
    templateInfoConfig.image = data.imgSrc;
    templateInfoConfig.title = data.templateName;
}