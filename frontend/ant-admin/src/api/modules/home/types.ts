export interface HomeState {
  hz: Hz;
  station: Station;
  tag: Station;
  queue: Queue;
}

interface Queue {
  updating: number;
  updated: number;
  timeout: number;
}

interface Station {
  offline: number;
  online: number;
}

interface Hz {
  // @ts-ignore
  [key in string]: string;
}
