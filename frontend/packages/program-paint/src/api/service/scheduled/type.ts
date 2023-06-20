export interface Scheduled {
  id: string;
  name: string;
  type: string;
  start: string;
  stop: string;
  details: {
    work: number[];
    goods: number[];
    fields: {
      retailPrice: number;
      memberPrice: number;
      salePrice: number;
    };
  };
  status: string;
  deptId: string;
}
