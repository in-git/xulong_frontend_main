export interface ScreenType {
  count?: number;
  type: string;
  row: number;
  column: number;
}
export const screenTypes: ScreenType[] = [
  {
    count: 1,
    type: 'normal',
    row: 1,
    column: 1,
  },
  {
    count: 2,
    type: 'horizontal',
    row: 2,
    column: 1,
  },
  {
    type: 'vertical',
    row: 1,
    column: 2,
  },
];
