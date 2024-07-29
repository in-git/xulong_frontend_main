export interface IResolution {
  resolutionId: string;
  width: number;
  height: number;
  description: any;
  dpi: number;
  scale: number;
  code: string;
  toRotate: "1" | "0";
  mode: string;
  color: string;
}
