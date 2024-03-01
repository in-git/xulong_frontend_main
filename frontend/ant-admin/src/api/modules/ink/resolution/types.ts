export interface Resolution {
  resolutionId: string;
  width: number;
  height: number;
  code: string;
  color: string;
  description: string;
  dpi: number;
  mode: string;
  scale: number;
  toRotate: '0' | '1';
}
