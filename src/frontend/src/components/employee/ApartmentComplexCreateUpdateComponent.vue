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
                            <input type="text" v-model="name" required>
                            <span class="omrs-input-label">Название</span>
                        </label>
                    </div>
                </section>
                <footer class="modal-footer">
                    <div class="btnPart">
                        <button type="reset" class="btn btn_white">Очистить</button>
                    </div>
                    <div class="btnPart">
                        <button type="button" @click="create" class="btn btn_yellow">{{ isCreateProp === true ? "Создать" : "Сохранить" }}</button>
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
import ApartmentComplexService from '@/services/ApartmentComplexService';

export default {
    data(){
        return {
            id: null,
            name: ''
        };
    },
    props: {
        idProp: {
            type: undefined,
            required: false
        },
        nameProp: {
            type: String,
            required: false
        },
        isCreateProp: {
            type: Boolean,
            required: true
        }
    },
    methods: {
        close() {
            this.$emit('close');
        },
        create(){
            if (this.isCreateProp === true) {
                ApartmentComplexService.create(this.name, this.$store.getters.getToken)
                .then(response => {
                    location.reload();
                })
                .catch(error => {
                    alert("Не удалось добавить ЖК");
                });
            }
            else {
                ApartmentComplexService.edit(this.id, this.name, this.$store.getters.getToken)
                .then(response => {
                    location.reload();
                })
                .catch(error => {
                    alert("Не удалось изменить данные ЖК");
                })
            }
        }
    },
    created() {
        if(this.isCreateProp === true){
            this.id = null;
            this.name = '';
        }
        else{
            this.id = this.idProp;
            this.name = this.nameProp;
        }
    }
}
</script>