interface PublishTime {
  type: string;
  start: string;
  end: string;
  work: string[];
}

interface Material {
  name: string;
  second: number;
  url: string;
}

interface Publicize {
  name: string;
  publicizeSize: string;
  materials: Material[];
  type: "0" | "1" | "2";
  objects: string[];
  id?: string;
  publishTime: PublishTime[];
}
