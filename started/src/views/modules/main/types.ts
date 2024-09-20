export interface FrontendConfig {
  port: string;
  host: string;
  lang: string;
  path: string;
  mode: 'production' | 'development';
  name: string;
}
