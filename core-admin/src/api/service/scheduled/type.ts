export interface Scheduled {
  id: string;
  name: string;
  type: string;
  start: string;
  stop: string;
  details: string;
  status: string;
  deptId: string;
}

interface TemplateResolution{
  resolutionId:string
  templateId:string
}
export interface ScheduledDetails {
  work: string[];
  goods: string[];
  fields: [];
  template: TemplateResolution[];
}
