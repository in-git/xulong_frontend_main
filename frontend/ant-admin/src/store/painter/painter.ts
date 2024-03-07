import type { AdditionalField } from '@/api/modules/data/field/types';
import { defineStore } from 'pinia';
interface Painter {
  handleType: 'handles' | 'borders';
  handleSize: number;
  additionalFields: AdditionalField[];
}
const usePainterStore = defineStore('painter', {
  state: (): Painter => ({
    handleType: 'borders',
    handleSize: 14,
    additionalFields: [],
  }),
  persist: true,
});

export { usePainterStore };
