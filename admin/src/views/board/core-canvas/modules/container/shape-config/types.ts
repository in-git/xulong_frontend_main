interface allOssInterface {
  region: string; //  地域节点，必填
  accessKeyId: string; //  用户id，必填
  accessKeySecret: string; //  访问密钥，必填
  bucket: string; //  bucket名称，qjdev-pred-voices
  path?: string; //  路径，默认为""，用户长传到指定文件夹
  secure?: boolean; //  指示OSS客户端使用 HTTPS:true HTTP:false
  parallel?: number; //  分片数量
  partSize?: number; //  分片大小
  defaultName?: boolean; //  是否使用默认名称
  length?: number; //  随机名称长度
}
