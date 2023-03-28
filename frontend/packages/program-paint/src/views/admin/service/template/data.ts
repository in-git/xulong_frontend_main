import { IResolution, listResolution } from '@/api/service/resolution/resolution'
import { listTemplate } from '@/api/service/template/template'
import { ITemplate } from '@/api/service/template/types';
import { paginationProps } from 'ant-design-vue/lib/pagination';
import { ref } from 'vue'
export const resolutionList =ref()
export const tableConfig  =ref({
    data:[] as Array<ITemplate>,
    pageSize:10,
    total:0,
    current:1
})
export const getResolution=()=>{
    listResolution().then((res)=>{
        const rows = res.rows as Array<IResolution>
        resolutionList.value=rows.map((item:IResolution)=>{
            return{
                value: item.resolutionId,
                label: item.description,
            }
        })
    })
  }
export const getTemplateList=()=>{
    listTemplate({
        pageSize:tableConfig.value.pageSize,
        pageNum:tableConfig.value.current,
    }).then((res) => {
        tableConfig.value.data = res.rows;
        tableConfig.value.total = res.total;
      });
}