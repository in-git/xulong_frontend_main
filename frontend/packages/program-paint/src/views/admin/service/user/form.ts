import { ref } from "vue";


const formData ={
    show: false,
    userName: "",
    nickName: "",
    telephone: "",
    admin: false,
    password:"",
    roles:[]
}
export const formModal = ref(formData);

export const resetForm = ()=>{
    formModal.value={...formData}
}
