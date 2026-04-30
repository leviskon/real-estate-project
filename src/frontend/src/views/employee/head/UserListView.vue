<template>
    <div class="tcontainer">
      <div style="text-align: center; font-size: 1.3vw;"><h1>Сотрудники</h1></div>
      <table>
        <thead>
          <tr>
            <th><h1>ID</h1></th>
            <th><h1>ФИО</h1></th>
            <th><h1>Email</h1></th>
            <th><h1>Тел. номер</h1></th>
            <th><h1>Роль</h1></th>
            <th><h1>Дата и время</h1></th>
            <th></th>
          </tr>
        </thead>
        <tbody>
          <tr v-for="user, index in users" :key="index">
            <td>{{ user.id }}</td>
            <td>{{ user.fullName }}</td>
            <td>{{ user.email }}</td>
            <td>{{ user.phoneNumber }}</td>
            <td>{{ user.role }}</td>
            <td>{{ user.createDateTime }}</td>
            <td><img class="icon-button" @click="deleteById(user.id)" src="@/assets/images/deleteicon.svg" alt="Del"/></td>
          </tr>
        </tbody>
      </table>
      <VueAwesomePaginate  v-if="users.length != 0"
            :total-items="totalPages"
            v-model="currentPage"
            :items-per-page="1"
            :max-pages-shown="5"
            :show-jump-buttons="true"
            :on-click="filter"/>
      <button class="fixed-button" @click="callModal"><img src="@/assets/images/plus.svg"/></button>
      <UserCreateComponent v-if="isShowModal" @close="close"/>
    </div>
</template>

<style>
</style>

<script>
import UserCreateComponent from '@/components/employee/UserCreateComponent.vue';
import UserService from '@/services/UserService';

export default{
    data(){
        return {
            users: [],
            isShowModal:false,
            currentPage: 1,
            totalPages: 1
        };
    },
    components:{
      UserCreateComponent
    },
    methods: {
      deleteById(id){
        let flag = confirm("Вы действительно хотите удалить этого сотрудника?");
        if(flag === true){
          UserService.deleteUserById(id, this.$store.getters.getToken)
          .then(response => {
            alert(response.data);
            location.reload();
          })
          .catch(error => {
            alert("Не удалось удалить сотрудника");
          });
        }
      },
      close(){
        this.isShowModal = false;
      },
      callModal(){
        this.isShowModal = true;
      },
      filter(page){
        let role = this.$store.getters.getRole;

        if(role === 'ADMIN'){
          UserService.getAllUsersForAdmin(page - 1, this.$store.getters.getToken)
          .then(response => {
            this.users = response.data.users;
            this.currentPage = response.data.currentPage + 1;
            this.totalPages = response.data.totalPages;
          })
          .catch(error => {
            console.log(error);
          })
        }
        else if(role === 'HEAD'){
          UserService.getAllAgents(page - 1, this.$store.getters.getToken)
          .then(response => {
            this.users = response.data.users;
            this.currentPage = response.data.currentPage + 1;
            this.totalPages = response.data.totalPages;
          })
          .catch(error => {
            console.log(error);
          })
        }
      }
    },
    created(){
      if(!(this.$store.getters.getRole === 'ADMIN' || this.$store.getters.getRole === 'HEAD')){
            this.$router.push('/not-found');
            return;
      }
      this.filter(1);
    }
}
</script>