import { useCloned } from '@vueuse/core';
import { userForm, userList, visible, type UserForm } from './data';

export const remove = (id: string) => {
  userList.value = userList.value.filter(e => e.id !== id);
};
export const edit = (item: UserForm) => {
  userForm.value = useCloned(item).cloned.value;
  visible.value = true;
};
