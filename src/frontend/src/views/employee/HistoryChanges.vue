<template>
    <div class="tcontainer">
      <div style="text-align: center; font-size: 1.3vw;"><h1>История</h1></div>
      <table>
        <thead>
          <tr>
            <th><h1>ID</h1></th>
            <th><h1>Дата и время</h1></th>
            <th><h1>Действие</h1></th>
            <th><h1>Недвижимость</h1></th>
            <th><h1>Старые значения</h1></th>
            <th><h1>Новые значения</h1></th>
            <th><h1>Агент</h1></th>
          </tr>
        </thead>
        <tbody>
          <tr v-for="history in histories">
            <td @click="$router.push('/offer/' + history.realEstateId)">{{ history.realEstateId }}</td>
            <td>{{ history.dateTime }}</td>
            <td>{{ history.action }}</td>
            <td>{{ history.realEstateInfo }}</td>
            <td>{{ history.oldData }}</td>
            <td>{{ history.newData }}</td>
            <td>{{ history.realtorFullName }}</td>
          </tr>
        </tbody>
      </table>
      <VueAwesomePaginate  v-if="histories.length != 0"
            :total-items="totalPages"
            v-model="currentPage"
            :items-per-page="1"
            :max-pages-shown="5"
            :show-jump-buttons="true"
            :on-click="filter"/>
    </div>
</template>

<style>
</style>

<script>
import HistoryChanges from '@/services/HistoryChangesService';

export default{
    data(){
        return {
            histories: [],
            currentPage: 1,
            totalPages: 1
        };
    },
    methods: {
      filter(page){
        HistoryChanges.getAll(page - 1, this.$store.getters.getToken)
        .then(response => {
          this.histories = response.data.histories;
          this.currentPage = response.data.currentPage + 1;
          this.totalPages = response.data.totalPages;
          console.log(this.histories);
        })
      }
    },
    created(){
      if(!(this.$store.getters.getRole === 'ADMIN' || this.$store.getters.getRole === 'HEAD') ){
            this.$router.push('/not-found');
            return;
        }
      HistoryChanges.getAll(0, this.$store.getters.getToken)
      .then(response => {
        this.histories = response.data.histories;
        this.currentPage = response.data.currentPage + 1;
        this.totalPages = response.data.totalPages;
        console.log(this.histories);
      })
    }
}
</script>