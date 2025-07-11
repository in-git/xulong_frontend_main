export const connectionType = [
  {
    label: 'FTP',
    value: 'FTP',
  },
  {
    label: 'Data source',
    value: 'SQL',
  },
  {
    label: 'API',
    value: 'API',
  },
  {
    label: 'Electronic scale',
    value: 'Electronic',
  },
];

export const sqlType = [
  {
    label: 'Mysql',
    value: 'mysql',
  },
  {
    label: 'Postgresql',
    value: 'postgresql',
  },
  {
    label: 'Sqlite',
    value: 'sqlite',
  },
];

export const electronicScaleBrand = [
  {
    label: 'Pos',
    value: 'pos',
  },
  {
    label: 'Scale',
    value: 'scale',
  },
];

export const cashierPlatformList = [
  {
    label: '思迅',
    value: 'SX',
    children: [
      {
        label: '商云',
        value: 'sy',
      },
    ],
  },
  {
    label: '科迈',
    value: 'km',
  },
];
