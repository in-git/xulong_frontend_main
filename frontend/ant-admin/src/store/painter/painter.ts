import { defineStore } from 'pinia';
import type { Painter } from './types';

const usePainterStore = defineStore('painter', {
  state: (): Painter => ({
    handleType: 'borders',
    handleSize: 14,
    additionalFields: [],
    dashed: true,
  }),
  persist: true,
});

export { usePainterStore };
