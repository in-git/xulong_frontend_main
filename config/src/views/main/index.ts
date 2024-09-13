import type { UserForm } from './user/data';

interface Form {
  clientTypeName: string;
  users: UserForm[];
  refs: any[];
  excelColumn: any[];
}

export const mainForm = ref<Form>({
  clientTypeName: '',
  users: [],
  refs: [],
  excelColumn: [],
});
