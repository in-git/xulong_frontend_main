export interface Scheduled {
  id: string;
  name: string;
  type: string;
  start: string;
  stop: string;
  details:string;
  status: string;
  deptId: string;
}
export interface ScheduledDetails{
  work: string[];
    goods: string[];
    fields: {
      retailPrice: number;
      memberPrice: number;
      salePrice: number;
    };
}