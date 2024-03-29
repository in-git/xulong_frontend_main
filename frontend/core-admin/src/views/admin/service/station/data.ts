import { listStation } from "@/api/service/station/station";
import { Station } from "@/api/service/station/types";
import { IQueryParams } from "@/interface/http/IAxios";
import { ref } from "vue";

export const stationLoading = ref(true);
export const showStation = ref(false);

const queryObject: IQueryParams = {
  pageNum: 1,
  total: 0,
  pageSize: 10,
  scope: "3"
};

export const stationQuery = ref<IQueryParams>({
  ...queryObject
});

export const stationData = ref<Station[]>([]);

export const newStationColumns = [
  { title: "基站编码", dataIndex: "stationNum" },
  { title: "基站IP", dataIndex: "stationIp" },
  { title: "操作", dataIndex: "option" }
];

export const getStationList = async () => {
  stationLoading.value = true;
  try {
    const { rows, total } = await listStation({
      pageNum: stationQuery.value.pageNum,
      pageSize: stationQuery.value.pageSize,
      orderByColumn: "station_id",
      isAsc: "desc",
      scope: stationQuery.value.scope,
      total: 0
    });
    stationData.value = rows;
    stationQuery.value.total = total;
    stationLoading.value = false;
  } catch (error) {
    stationLoading.value = false;
  }
};
