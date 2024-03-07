import { defineStore } from 'pinia';
interface Painter {
  handleType: 'handles' | 'borders';
  handleSize: number;
}
const usePainterStore = defineStore('painter', {
  state: (): Painter => ({
    handleType: 'borders',
    handleSize: 14,
  }),
  persist: true,
});

export { usePainterStore };
