export interface IStore {
  modal: boolean;
  id: string;
  parentId: string;
  storeName: string;
  storeManager: string;
  telephone: string;
  equipmentCount: number | null;
  createTime: string;
  username: string;
  password: string;
}
