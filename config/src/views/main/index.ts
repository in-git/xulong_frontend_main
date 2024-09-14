import { resetForm, userList, type UserForm } from './user/data';

export interface MainForm {
  clientTypeName: string;
  users: UserForm[];
  refs: any[];
  excelColumn: any[];
}
let form: MainForm = {
  clientTypeName: 'SiXun',
  users: [],
  refs: [],
  excelColumn: [],
};
export const mainForm = ref<MainForm>({ ...form });
export const historyList = ref<MainForm[]>([]);
export const resetMainForm = () => {
  resetForm();
  userList.value = [];
  mainForm.value = {
    ...form,
  };
};
