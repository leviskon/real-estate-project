<template >
    <div class="modal-backdrop">
      <div class="modal" style="top:5%">
        <header class="modal-header">
          <span class="modal__title">{{title}}</span>
          <img class="btn-close" @click="close" src="./../../assets/images/icons8-closered.svg" alt="X">
        </header>
        <form>
            <section class="modal-body">
            <div class="omrs-input-group">
                <label class="omrs-input-underlined">
                    <input type="text" v-model="user.fullName" required>
                    <span class="omrs-input-label">ФИО</span>
                </label>
			</div>
            <div class="omrs-input-group">
                <label class="omrs-input-underlined">
                    <input type="text" v-model="user.email" required>
                    <span class="omrs-input-label">Email</span>
                </label>
			</div>
            <div class="omrs-input-group">
                <label class="omrs-input-underlined">
                    <input type="password" v-model="user.password" required>
                    <span class="omrs-input-label">Пароль</span>
                </label>
			</div>
            <div class="omrs-input-group">
                <label class="omrs-input-underlined">
                    <input type="password" v-model="user.repeatPassword" required>
                    <span class="omrs-input-label">Повторите пароль</span>
                </label>
			</div>
            <div class="omrs-input-group">
                <label class="omrs-input-underlined">
                    <input type="text" v-model="user.phoneNumber" required>
                    <span class="omrs-input-label">Тел. номер</span>
                </label>
			</div>
            <select class="select_item" v-model="user.role">
                <option value = "" selected>Выберите</option>
                <option value = "AGENT">Агент</option>
                <option value = "HEAD" v-if="$store.getters.getRole === 'ADMIN'">Руководитель</option>
            </select>
        </section>
        <footer class="modal-footer">
            <div class="btnPart">
                <button type="reset" class="btn btn_white">Очистить</button>
            </div>
            <div class="btnPart">
                <button type="button" @click="create" class="btn btn_yellow">Создать</button>
            </div>
        </footer>            
        </form>
      </div>
    </div>
</template>

<style>
.modal-backdrop {
    cursor: default;
    position: fixed;
    z-index: 999;
    top: 0;
    bottom: 0;
    left: 0;
    right: 0;
    background-color: rgba(0, 0, 0, 0.3);
    display: flex;
    justify-content: center;
    align-items: center;
}

form{
    width: 70%;
    align-items: center;
}
  
.modal {
    position: relative;
    padding: 30px 5px 40px 5px;
    width: 32%;
    bottom: 10%;
    background: #FFFFFF;
    display: flex;
    cursor: default;
    flex-direction: column;
    border-radius: 8px;
    align-items: center;
    &__title {
        font-weight: 600;
        font-size: 24px;
        display: block;
        color: var(--black-title);
        margin-bottom: 30px;
    }
    &-footer {
        margin-top: 30px;
        display: flex;
    }
}

option:checked{
    background-color: #d5b500;
}

.modal-body{
    text-align: center;
    width: 100%;
}

.modal-footer{
    margin-top: 10%;
    width: 100%;
}


@media (max-width: 1500px) {

    .modal {
        width: 36%; /* Adjust modal width for smaller screens */
        bottom: 10%; /* Adjust modal bottom for smaller screens */
    }
}

@media (max-width: 1200px) {

.modal {
    width: 40%; /* Adjust modal width for smaller screens */
    bottom: 12%; /* Adjust modal bottom for smaller screens */
}
}

@media (max-width: 1200px) {

.modal {
    width: 50%; /* Adjust modal width for smaller screens */
    bottom: 15%; /* Adjust modal bottom for smaller screens */
}
}

@media (max-width: 900px) {

.modal {
    width: 60%; /* Adjust modal width for smaller screens */
}
}

@media (max-width: 600px) {

.modal {
    width: 70%; /* Adjust modal width for smaller screens */
}
}

/* Further adjustments for even smaller screens */
@media (max-width: 480px) {
    .modal {
        width: 85%; /* Further adjust modal width for even smaller screens */
    }
}

</style>

<script>
import UserService from '@/services/UserService';

export default {
    data(){
        return {
            user:{
                fullName:"",
                email: "",
                password: "",
                repeatPassword:"",
                phoneNumber: "",
                role: ""
            },
        };
    },
    methods: {
        close() {
          this.$emit('close');
        },
        create(){
            console.log(this.user.password);
            UserService.createUser(this.user, this.$store.getters.getToken)
            .then(response => {
                location.reload();
            })
            .catch(error => {
                alert(error.response.data);
            })
        }
    }
}
</script>