import type { AdditionalField } from '@/api/modules/data/field/types';

export interface Painter {
  handleType: 'handles' | 'borders';
  handleSize: number;
  dashed: boolean;
  additionalFields: AdditionalField[];
}
