import type { Scope } from '@/types/management';

interface ScopeOption {
  label: string;
  value: Scope;
}
export const scopeOptions: ScopeOption[] = [
  {
    label: 'Self',
    value: '0',
  },
  {
    label: 'Sub store',
    value: '1',
  },
  {
    label: 'This store and sub-store',
    value: '2',
  },
  {
    label: 'All',
    value: '3',
  },
];

export const deviceColorOptions = [
  {
    label: 'BW',
    value: '0',
  },
  {
    label: 'BWR',
    value: '1',
  },
  {
    label: 'BWY',
    value: '2',
  },
];
export const filedOptions = [
  {
    label: 'Text',
    value: '0',
  },
  {
    label: 'Number',
    value: '1',
  },
  {
    label: 'Picture',
    value: '2',
  },
];
