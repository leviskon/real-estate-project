<template>
    <div>
        <!-- Индикатор загрузки -->
        <div class="page__loading" v-if="isLoading">
            <div class="spinner"></div>
            <p class="loading-text">Загрузка данных...</p>
        </div>

        <div class="clcontainer" v-if="!isLoading">
            <div class="type-selector-card" v-if="isCreate===true">
                <h2 class="type-selector-title">Создание объекта недвижимости</h2>
                <div class="type-selector-content">
                    <label for="tt" class="type-selector-label">Выберите тип недвижимости</label>
                    <div class="type-selector-dropdown">
                        <multiselect
                        id="tt"
                        v-model="type"
                        :options="types" 
                        track-by="value" label="name"  :searchable="true" :close-on-select="true" 
                        selectLabel=""
                        selectedLabel="Выбрано"
                        deselectLabel="Нажмите чтобы удалить"
                        placeholder="Выберите тип">
                            <template slot="singleLabel" slot-scope="{ ss }">
                                {{ ss.name }}
                            </template>
                            <template v-slot:noResult><span>Ничего не найдено</span></template>
                            <template v-slot:noOptions><span>Ничего не найдено</span></template>
                        </multiselect>
                    </div>
                </div>
            </div>
            <RealEstateApartmentCreateUpdate v-if="(type && type.value && type.value==='APARTMENT') || (type && type === 'Квартира')" :is-create-prop="isCreate" :real-estate-prop="realEstate" :id-prop="id"/>
            <RealEstateHouseCreateUpdate v-if="(type && type.value && type.value==='HOUSE') || (type && type === 'Дом / Особняк')" :is-create-prop="isCreate" :real-estate-prop="realEstate" :id-prop="id"/>
            <RealEstateCommercialCreateUpdate v-if="(type && type.value && type.value==='COMMERCIAL') || (type && type === 'Коммерческая')" :is-create-prop="isCreate" :real-estate-prop="realEstate" :id-prop="id"/>
            <RealEstatePlotCreateUpdate v-if="(type && type.value && type.value==='PLOT') || (type && type === 'Участок')" :is-create-prop="isCreate" :real-estate-prop="realEstate" :id-prop="id"/>
        </div>
    </div>
</template>

<style scoped>
.page__loading {
  width: 100%;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 100px 20px;
  gap: 20px;
  min-height: 400px;
}

.page__loading .spinner {
  width: 60px;
  height: 60px;
  border: 5px solid #f3f3f3;
  border-top: 5px solid #3498db;
  border-radius: 50%;
  animation: spin 1s linear infinite;
}

@keyframes spin {
  0% { transform: rotate(0deg); }
  100% { transform: rotate(360deg); }
}

.page__loading .loading-text {
  margin: 0;
  font-size: 18px;
  font-weight: 500;
  color: #666;
  font-family: 'Poppins', sans-serif;
}

.type-selector-card {
    background-color: white;
    border-radius: 15px;
    padding: 2.5rem;
    margin-bottom: 2rem;
    box-shadow: 0 2px 12px rgba(0, 0, 0, 0.08);
    max-width: 650px;
    margin-left: auto;
    margin-right: auto;
}

.type-selector-title {
    font-size: 24px;
    font-weight: 600;
    color: #1a1a1a;
    margin: 0 0 1.5rem 0;
    padding-bottom: 1rem;
    border-bottom: 2px solid #f0f0f0;
}

.type-selector-content {
    display: flex;
    flex-direction: column;
    gap: 1rem;
}

.type-selector-label {
    font-size: 14px;
    font-weight: 500;
    color: #555;
}

.type-selector-dropdown {
    width: 100%;
}

@media (max-width: 768px) {
    .type-selector-card {
        padding: 2rem;
        max-width: 100%;
    }
    
    .type-selector-title {
        font-size: 20px;
    }
}

@media (max-width: 480px) {
    .type-selector-card {
        padding: 1.5rem;
    }
    
    .type-selector-title {
        font-size: 18px;
    }
}
</style>

<script>
import RealEstateApartmentCreateUpdate from '@/components/employee/real_estate/RealEstateApartmentCreateUpdateComponent.vue';
import RealEstateHouseCreateUpdate from '@/components/employee/real_estate/RealEstateHouseCreateUpdateComponent.vue';
import RealEstateCommercialCreateUpdate from '@/components/employee/real_estate/RealEstateCommercialCreateUpdateComponent.vue';
import RealEstatePlotCreateUpdate from '@/components/employee/real_estate/RealEstatePlotCreateUpdateComponent.vue';
import RealEstateService from '@/services/RealEstateService';
import Multiselect from 'vue-multiselect';

export default{
    data(){
        return {
            isCreate: true,
            isLoading: false,
            type: null,
            id: null,
            types:[
                {
                    name: "Квартира",
                    value: "APARTMENT"
                },
                {
                    name: "Дом / Особняк",
                    value: "HOUSE"
                },
                {
                    name: "Коммерческая",
                    value: "COMMERCIAL"
                },
                {
                    name: "Участок",
                    value: "PLOT"
                }
            ],
            realEstate: null
        }
    },
    components: {
        RealEstateApartmentCreateUpdate,
        RealEstateHouseCreateUpdate,
        RealEstateCommercialCreateUpdate,
        RealEstatePlotCreateUpdate,
        Multiselect
    },
    created(){
        window.scrollTo(0, 0);
        if(!this.$store.getters.getToken){
            this.$router.push('/not-found');
            return;
        }
        if(this.$route.path.includes('/real-estate/update/')){
            this.isCreate = false;
            this.isLoading = true;
            this.id = this.$route.params.id
            RealEstateService.getByIdSpec(this.id, this.$store.getters.getToken)
            .then(response => {
                this.realEstate = response.data;
                this.type = this.realEstate.type;
            })
            .catch(error => {
                this.$router.push('/not-found');
                return;
            })
            .finally(() => {
                this.isLoading = false;
            });
        }
    }

}

</script>