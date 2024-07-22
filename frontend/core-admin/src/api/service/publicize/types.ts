import { ScheduleTypeEnum } from "@/enum/system.enum";

interface PublishTime {
  start: string;
  end: string;
  work: string[];
  id: string;
}

interface Material {
  name: string;
  second: number;
  url: string;
  id: string;
}

export interface Publicize {
  name: string;
  publicizeSize: string;
  materials: Material[];
  type: ScheduleTypeEnum;
  objects: string[];
  id?: string;
  publishTime: PublishTime[];
  timeZone: string;
  publishStatus: "1" | "0";
}
