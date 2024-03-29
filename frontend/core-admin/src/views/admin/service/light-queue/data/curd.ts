import { lightQueueList } from "@/api/service/light-queue/light-queue";
import { lightQueueQuery, lightQueueTable } from "./table";

export const getLightQueueList = async () => {
  const data = await lightQueueList(lightQueueQuery.value);
  lightQueueTable.value.data = data.rows;
};

export const delLightQueue = () => {};
