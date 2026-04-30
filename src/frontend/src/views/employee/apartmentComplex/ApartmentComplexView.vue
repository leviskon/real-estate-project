<template>
    <div class="tcontainer">
      <div style="text-align: center; font-size: 1.3vw;"><h1>Жилые комплексы</h1></div>
      <table>
        <thead>
          <tr>
            <th><h1>ID</h1></th>
            <th><h1>Название</h1></th>
            <th></th>
          </tr>
        </thead>
        <tbody>
          <tr v-for="apartmentComplex, index in apartmentComplexes" :key="index">
            <td>{{ apartmentComplex.id }}</td>
            <td>{{ apartmentComplex.name }}</td>
            <td><img class="icon-button" @click="callModal(apartmentComplex.id, apartmentComplex.name, false)" src="@/assets/images/editicon.svg" alt="Edit"/></td>
          </tr>
        </tbody>
      </table>
      <button class="fixed-button" @click="callModal(null, null, true)"><img src="@/assets/images/plus.svg"/></button>
      <ApartmentComplexCreateUpdateComponent v-if="isShowModal" @close="close" :id-prop="idProp" :name-prop="nameProp" :is-create-prop="isCreateProp"/>
    </div>
</template>

<style>
th:last-child {
  width: 10%;
}
td:last-child {
  width: 10%;
}
</style>

<script>
import ApartmentComplexCreateUpdateComponent from '@/components/employee/ApartmentComplexCreateUpdateComponent.vue';
import ApartmentComplexService from '@/services/ApartmentComplexService';

export default{
    data(){
        return {
          apartmentComplexes: [],
          isShowModal:false,
          idProp:null,
          nameProp:'',
          isCreateProp: false
        };
    },
    created() {
        if(!(this.$store.getters.getRole === 'ADMIN' || this.$store.getters.getRole === 'HEAD')) {
            this.$router.push('/not-found');
            return;
        }
        ApartmentComplexService.getAll()
        .then(response => {
            this.apartmentComplexes = response.data;
        })
    },
    components: {
        ApartmentComplexCreateUpdateComponent
    },
    methods: {
        close() {
            this.isShowModal = false;
        },
        callModal(id, name, isCreate) {
            if (isCreate) {
                this.idProp = null;
                this.nameProp = "";
            }
            else {
                this.idProp = id;
                this.nameProp = name;
            }
            this.isCreateProp = isCreate;
            this.isShowModal = true;

            console.log(this.idProp);
            console.log(this.nameProp);
            console.log(this.isShowModal);

        }
    }
}
</script>