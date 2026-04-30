<template>
    <div>
        <div class="clcontainer">
            <div class="cl_content_spec_d" style="background-color: white; border-radius: 15px; padding: 1px; padding-bottom: 5%; height: auto;" v-if="isCreate===true">
                <div class="cl_content_item">
                    <label style="margin-left: 15%;" for="tt" class="omrs-input-label">Тип недвижимости:</label>
                    <div class="cl_mlselect" style="margin: auto; width: 70%;">
                        <multiselect
                        id="tt"
                        v-model="type"
                        :options="types" 
                        track-by="value" label="name"  :searchable="true" :close-on-select="true" 
                        selectLabel=""
                        selectedLabel="Выбрано"
                        deselectLabel="Нажмите чтобы удалить"
                        placeholder="Выберите">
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

<style>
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
            this.id = this.$route.params.id
            RealEstateService.getByIdSpec(this.id, this.$store.getters.getToken)
            .then(response => {
                this.realEstate = response.data;
                this.type = this.realEstate.type;
            })
            .catch(error => {
                this.$router.push('/not-found');
                return;
            });
        }
    }

}

</script>