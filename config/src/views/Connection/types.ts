export type ConnectionType = 'FTP' | 'SQL' | 'API' | 'Electronic' | '';

export type Fields = {
  origin: string;
  target: string;
  id: string;
};

export type FTP = {
  ip: string;
  port: string;
  username: string;
  password: string;
  filePath: string;
};

export type SQL = {
  ip: string;
  port: string;
  account: string;
  password: string;
  type: string;
  sqlStatement: string;
  name: string;
};

export type Store = {
  storeType: string;
  storePassword: string;
  storeAccount: string;
  storeName: string;
};

export type API = {
  developerKey: string;
  secretKey: string;
  merchantID: string;
  storeCodeGID: string;
};

export type DataConnectionForm = {
  type: ConnectionType;
  ftp: FTP;
  sql: SQL;
  api: API;
  filed: Fields[];
  store: Store;
  cashierPlatform: string;
  electronicScaleBrand: string;
};
