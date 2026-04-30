import axios from "axios";

export default function getCurrency(){ 
    let resp = null;
    axios.get(
        'https://banks.kg/rates'
        )
    .then(response => resp = response.data)
    .catch(error => error);

    if (resp){
        console.log(resp);
    }
    else return null;
}