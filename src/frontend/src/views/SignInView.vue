<template>
    <div class="__container">
        <div class="__full__screen">
            <div class="sign__in__block">
                <h1>Авторизация</h1>
                <form class="sign__in__block__content" @submit.prevent="signIn()">
                    <div class="omrs-input-group">
                        <label class="omrs-input-underlined">
                            <input type="text" v-model="login" required>
                            <span class="omrs-input-label">Логин</span>
                        </label>
                    </div>
                    <div class="omrs-input-group">
                        <label class="omrs-input-underlined">
                            <input type="password" v-model="password" required>
                            <span class="omrs-input-label">Пароль</span>
                        </label>
                    </div>
                    <button type="submit" class="button-48" role="button"><span class="text">Войти</span></button>
                </form>
            </div>
        </div>
    </div>
</template>

<script>
import UserService from '../services/UserService.js';

export default {
    data() {
        return {
            login: "",
            password: ""
        }
    },
    methods: {
        signIn() {
            UserService.signIn(this.login, this.password)
            .then(response => {
                if (response.status == 200) {
                    this.$store.commit("setCredentials", {
                        token: "Bearer " + response.data.accessToken,
                        role: response.data.role,
                        email: response.data.email,
                        fullName: response.data.fullName,
                        phone: response.data.phoneNumber
                    });
                    sessionStorage.setItem("token", "Bearer " + response.data.accessToken);
                    sessionStorage.setItem("role", response.data.role);
                    sessionStorage.setItem("email", response.data.email);
                    sessionStorage.setItem("fullName", response.data.fullName);
                    sessionStorage.setItem("phone", response.data.phoneNumber);
                    this.$router.push("/");
                }
            })
            .catch(error => {
                alert("Авторизация не удалась!");
                console.log(error);
            });
        }
    }
    
}
</script>

<style>
.button-48 {
  appearance: none;
  background-color: #EBEBEB;
  border-width: 0;
  box-sizing: border-box;
  color: #000000;
  cursor: pointer;
  display: block;
  font-family: 'Calibri', sans-serif;
  font-size: 16px;
  font-weight: 600;
  letter-spacing: 0;
  line-height: 1em;
  margin: 0 auto;
  opacity: 1;
  outline: 0;
  padding: 1.5em 2.2em;
  position: relative;
  text-align: center;
  text-decoration: none;
  text-rendering: geometricprecision;
  text-transform: uppercase;
  transition: opacity 300ms cubic-bezier(.694, 0, 0.335, 1),background-color 100ms cubic-bezier(.694, 0, 0.335, 1),color 100ms cubic-bezier(.694, 0, 0.335, 1);
  user-select: none;
  -webkit-user-select: none;
  touch-action: manipulation;
  vertical-align: baseline;
  white-space: nowrap;
}

.button-48:before {
  animation: opacityFallbackOut .5s step-end forwards;
  backface-visibility: hidden;
  background-color: #F5D103;
  clip-path: polygon(-1% 0, 0 0, -25% 100%, -1% 100%);
  content: "";
  height: 100%;
  left: 0;
  position: absolute;
  top: 0;
  transform: translateZ(0);
  transition: clip-path .5s cubic-bezier(.165, 0.84, 0.44, 1), -webkit-clip-path .5s cubic-bezier(.165, 0.84, 0.44, 1);
  width: 100%;
}

.button-48:hover:before {
  animation: opacityFallbackIn 0s step-start forwards;
  clip-path: polygon(0 0, 101% 0, 101% 101%, 0 101%);
}

.button-48:after {
  background-color: #FFFFFF;
}

.button-48 span {
  z-index: 1;
  position: relative;
}
</style>