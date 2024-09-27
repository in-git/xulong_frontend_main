import { resetForm, userList, type UserForm } from './user/data';

export interface MainForm {
  clientTypeName: string;
  users: UserForm[];
  refs: any[];
  excelColumn: any[];
  file: string;
}
let form: MainForm = {
  clientTypeName: 'Quadel',
  users: [],
  refs: [],
  excelColumn: [],
  file: '',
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
