import { setNickname } from '@/store/modules/user/utils';
import { ref } from 'vue';
import { listResolution } from '@/api/service/device/device';
import { getNickname, getToken } from '@/store/modules/user/utils';
import { nanoid } from 'nanoid';
import { IResolution } from '@/api/service/resolution/resolution';
export const resolutionlist = ref([] as Array<IResolution>)
/**
 * todo: 加载价签分辨率列表
 *
 * */
export const loadResolution = async () => {
    var token = getToken();
    if (!token) return;
    var list = await listResolution();

    if (list.code === 200) {
        resolutionlist.value=[]
        list.rows.forEach((item: any) => {
            resolutionlist.value.push({
                title: item.description,
                ...item,
                value: item.resolutionId,
            });
        });
    }
};



export const initNickname = () => {
    var nickname = getNickname()
    if (!nickname) {
        setNickname(nanoid().slice(0, 8))
    }
}