import { CSSProperties } from 'vue';
import { IShapeProps } from '@/interface/shape/IShape';

// eslint-disable-next-line import/prefer-default-export
export const rectStyle = (item: IShapeProps): CSSProperties => {
  return {
    backgroundColor: item.bgcolor,
  };
};
