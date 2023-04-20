import { setNickname } from '@/store/modules/user/utils';
import { shapeList } from '@/data/bus/shapes';
import { ref } from 'vue';
import { listResolution } from '@/api/service/device/device';
import { setStageInfo, setStageSize, stageConfig } from '@/data/bus/stage';
import { getNickname, getToken } from '@/store/modules/user/utils';
import { fullscreenLoading } from '@/plugins/fullscreen-loading';
import { getTemplate } from '@/api/service/template/template';
import { nanoid } from 'nanoid';
import { useRoute } from 'vue-router';
import { IResolution } from '@/api/service/resolution/resolution';
export const resolutionlist = ref([] as Array<IResolution>)
/**
 * todo: 加载价签尺寸列表
 *
 * */
export const loadResolution = async () => {
    var token = getToken();
    if (!token) return;
    var list = await listResolution();

    if (list.code === 200) {
        list.rows.forEach((item: any) => {
            resolutionlist.value.push({
                title: item.description,
                ...item,
                value: item.resolutionId,
            });
        });
    }
};

export const loadTemplate = async () => {
    var url = new URL(location.href);
    // var router = useRoute()
    var id = ""
    // var id = url.pathname.replace("/", "");
    /* 如果存在模板就加载模板，否则加载本地模板 */
    if (id) {
        var templateInfo = await getTemplate(id)
        var { templateData } = templateInfo.data
        shapeList.value = JSON.parse(templateData).templateList
        stageConfig.value = JSON.parse(templateData).stage
    } else {
        /* 加载本地模板 */
        if (resolutionlist.value.length === 0) return;
        var { width, height, scale, resolutionId } = resolutionlist.value[0];
        setStageSize(width, height, Number(scale));
        setStageInfo(resolutionId)
    }
    fullscreenLoading.value = false;
};


export const initNickname = () => {
    var nickname = getNickname()
    if (!nickname) {
        setNickname(nanoid().slice(0, 8))
    }
}