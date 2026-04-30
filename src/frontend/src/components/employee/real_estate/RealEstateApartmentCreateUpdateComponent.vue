<template>
    <div>
        <div class="cl_head">
            <h2>Квартира</h2>
        </div>
        <div class="cl_content cl_content_double" >
            <div class="cl_content_item">
                <div class="omrs-input-group omrs-input-group-w">
                    <label class="omrs-input-underlined">
                        <input type="number" min="1" v-model="item.roomsAmount" required>
                        <span class="omrs-input-label">Количество комнат</span>
                    </label>
                </div>
            </div>
            <div class="cl_content_item">
                <label for="ser" class="omrs-input-label">Серия:</label>
                <div class="cl_mlselect">
                    <multiselect
                    id="ser"
                    v-model="item.seriesId"
                    :options="seriesList" 
                    track-by="id" label="name"  :searchable="true" :close-on-select="true" 
                    selectLabel=""
                    selectedLabel="Выбрано"
                    deselectLabel="Нажмите чтобы удалить"
                    placeholder="Выберите серию">
                        <template slot="singleLabel" slot-scope="{ serie2 }">
                            {{ serie2.name }}
                        </template>
                        <template v-slot:noResult><span>Ничего не найдено</span></template>
                        <template v-slot:noOptions><span>Ничего не найдено</span></template>
                    </multiselect>
                </div>
            </div>
            <div class="cl_content_item">
                <label for="jk" class="omrs-input-label">ЖК:</label>
                <div class="cl_mlselect">
                    <multiselect
                    id="jk"
                    v-model="item.apartmentComplexId"
                    :options="apartmentComplexes" 
                    track-by="id" label="name"  :searchable="true" :close-on-select="true" 
                    selectLabel=""
                    selectedLabel="Выбрано"
                    deselectLabel="Нажмите чтобы удалить"
                    placeholder="Выберите жилой комплекс">
                        <template slot="singleLabel" slot-scope="{ jk }">
                            {{ jk.name }}
                        </template>
                        <template v-slot:noResult><span>Ничего не найдено</span></template>
                        <template v-slot:noOptions><span>Ничего не найдено</span></template>
                    </multiselect>
                </div>
            </div>
            <div class="cl_content_item">
                <div class="omrs-input-group omrs-input-group-w">
                    <label class="omrs-input-underlined">
                        <input type="number" min="0.00" step="0.01" v-model="item.area" required>
                        <span class="omrs-input-label">Площадь(м²)</span>
                    </label>
                </div>
            </div>
            <div class="cl_content_item">
                <div class="omrs-input-group omrs-input-group-w">
                    <label class="omrs-input-underlined">
                        <input type="number" min="0" v-model="item.floorAmount" required>
                        <span class="omrs-input-label">Количество этажей</span>
                    </label>
                </div>
            </div>
            <div class="cl_content_item">
                <div class="omrs-input-group omrs-input-group-w">
                    <label class="omrs-input-underlined">
                        <input type="min" min="0" v-model="item.floor" required>
                        <span class="omrs-input-label">Этажность</span>
                    </label>
                </div>
            </div>
            <div class="cl_content_item">
                <label for="comms" class="omrs-input-label">Коммуникации:</label>
                <div class="cl_mlselect">
                    <multiselect
                    id="comms"
                    v-model="item.communicationIds"
                    :options="communications" 
                    track-by="id" label="name"  
                    :searchable="true" 
                    selectLabel=""
                    selectedLabel="Выбрано"
                    :multiple="true"
                    deselectLabel="Нажмите чтобы удалить" 
                    :close-on-select="false" 
                    :clear-on-select="false"
                    placeholder="Выберите коммуникации">
                        <template slot="singleLabel" slot-scope="{ comm }">
                            {{ comm.name }}
                        </template>
                        <template v-slot:noResult><span>Ничего не найдено</span></template>
                        <template v-slot:noOptions><span>Ничего не найдено</span></template>
                    </multiselect>
                </div>
            </div>
            <div class="cl_content_item">
                <label for="docm" class="omrs-input-label">Документ:</label>
                <div class="cl_mlselect">
                    <multiselect
                    id="docm"
                    v-model="item.documentType"
                    :options="documentTypes" 
                    track-by="value" label="name"  :searchable="true" :close-on-select="true" 
                    selectLabel=""
                    selectedLabel="Выбрано"
                    deselectLabel="Нажмите чтобы удалить"
                    placeholder="Выберите вид документа">
                        <template slot="singleLabel" slot-scope="{ doc }">
                            {{ doc.name }}
                        </template>
                        <template v-slot:noResult><span>Ничего не найдено</span></template>
                        <template v-slot:noOptions><span>Ничего не найдено</span></template>
                    </multiselect>
                </div>
            </div>
            <div class="cl_content_item">
                <label for="state" class="omrs-input-label">Состояние:</label>
                <div class="cl_mlselect">
                    <multiselect
                    id="state"
                    v-model="item.state"
                    :options="states" 
                    track-by="value" label="name"  :searchable="true" :close-on-select="true" 
                    selectLabel=""
                    selectedLabel="Выбрано"
                    deselectLabel="Нажмите чтобы удалить"
                    placeholder="Выберите состояние">
                        <template slot="singleLabel" slot-scope="{ st }">
                            {{ st.name }}
                        </template>
                        <template v-slot:noResult><span>Ничего не найдено</span></template>
                        <template v-slot:noOptions><span>Ничего не найдено</span></template>
                    </multiselect>
                </div>
            </div>
            <div class="cl_content_item">
                <label for="furn" class="omrs-input-label">Мебель:</label>
                <div class="cl_mlselect">
                    <multiselect
                    id="furn"
                    v-model="item.furniture"
                    :options="furnitures" 
                    track-by="value" label="name"  :searchable="true" :close-on-select="true" 
                    selectLabel=""
                    selectedLabel="Выбрано"
                    deselectLabel="Нажмите чтобы удалить"
                    placeholder="Выберите">
                        <template slot="singleLabel" slot-scope="{ mb }">
                            {{ mb.name }}
                        </template>
                        <template v-slot:noResult><span>Ничего не найдено</span></template>
                        <template v-slot:noOptions><span>Ничего не найдено</span></template>
                    </multiselect>
                </div>
            </div>
            <div class="cl_content_item">
                <div class="omrs-input-group omrs-input-group-w">
                    <label class="omrs-input-underlined">
                        <input type="number" min="0.00" step="0.01" v-model="item.price" required>
                        <span class="omrs-input-label">Цена($)</span>
                    </label>
                </div>
            </div>
            <div class="cl_content_item">
                <div class="omrs-input-group omrs-input-group-w">
                    <label class="omrs-input-underlined">
                        <input type="number" min="0.00" step="0.01" v-model="item.handPrice" required>
                        <span class="omrs-input-label">Цена на руку($)</span>
                    </label>
                </div>
            </div>
            <div class="cl_content_item">
                <label for="pay" class="omrs-input-label">Оплата:</label>
                <div class="cl_mlselect">
                    <multiselect
                    id="pay"
                    v-model="item.paymentType"
                    :options="paymentTypes" 
                    track-by="value" label="name"  :searchable="true" :close-on-select="true" 
                    selectLabel=""
                    selectedLabel="Выбрано"
                    deselectLabel="Нажмите чтобы удалить"
                    placeholder="Выберите вип оплаты">
                        <template slot="singleLabel" slot-scope="{ pmnt }">
                            {{ pmnt.name }}
                        </template>
                        <template v-slot:noResult><span>Ничего не найдено</span></template>
                        <template v-slot:noOptions><span>Ничего не найдено</span></template>
                    </multiselect>
                </div>
            </div>
    
            <div class="cl_content_item">
                <label for="dltype" class="omrs-input-label">Тип сделки:</label>
                <div class="cl_mlselect">
                    <multiselect
                    id="dltype"
                    v-model="item.dealType"
                    :options="dealTypes" 
                    track-by="value" label="name"  :searchable="true" :close-on-select="true" 
                    selectLabel=""
                    selectedLabel="Выбрано"
                    deselectLabel="Нажмите чтобы удалить"
                    placeholder="Выберите тип сделки">
                        <template slot="singleLabel" slot-scope="{ dl }">
                            {{ dl.name }}
                        </template>
                        <template v-slot:noResult><span>Ничего не найдено</span></template>
                        <template v-slot:noOptions><span>Ничего не найдено</span></template>
                    </multiselect>
                </div>
            </div>
            <div class="cl_content_item">
                <label for="sta" class="omrs-input-label">Статус:</label>
                <div class="cl_mlselect">
                    <multiselect
                    id="sta"
                    v-model="item.status"
                    :options="statusList" 
                    track-by="value" label="name"  :searchable="true" :close-on-select="true" 
                    selectLabel=""
                    selectedLabel="Выбрано"
                    deselectLabel="Нажмите чтобы удалить"
                    placeholder="Выберите статус">
                        <template slot="singleLabel" slot-scope="{ ss }">
                            {{ ss.name }}
                        </template>
                        <template v-slot:noResult><span>Ничего не найдено</span></template>
                        <template v-slot:noOptions><span>Ничего не найдено</span></template>
                    </multiselect>
                </div>
            </div>
            <div class="cl_content_item">
                <label for="tp" class="omrs-input-label">Тип предложения:</label>
                <div class="cl_mlselect">
                    <multiselect
                    id="tp"
                    v-model="item.offerType"
                    :options="offerTypes" 
                    track-by="value" label="name"  :searchable="true" :close-on-select="true" 
                    selectLabel=""
                    selectedLabel="Выбрано"
                    deselectLabel="Нажмите чтобы удалить"
                    placeholder="Выберите">
                        <template slot="singleLabel" slot-scope="{ tpp }">
                            {{ tpp.name }}
                        </template>
                        <template v-slot:noResult><span>Ничего не найдено</span></template>
                        <template v-slot:noOptions><span>Ничего не найдено</span></template>
                    </multiselect>
                </div>
            </div>
            <div class="cl_content_item">
                <label for="dis" class="omrs-input-label">Район:</label>
                <div class="cl_mlselect">
                    <multiselect
                    id="dis"
                    v-model="item.subDistrictId"
                    :options="districts"
                    group-values="subDistrictDTOS"
                    group-label="name"
                    label="name"
                    track-by="id"
                    :searchable="true" 
                    :close-on-select="true" 
                    selectLabel=""
                    selectedLabel=""
                    deselectLabel="Нажмите чтобы удалить район"
                    deselectGroupLabel=""
                    placeholder="Выберите район">
                        <template slot="singleLabel" slot-scope="{ sbb }">
                            {{ sbb.name }}
                        </template>
                        <template v-slot:noResult><span>Ничего не найдено</span></template>
                        <template v-slot:noOptions><span>Ничего не найдено</span></template>
                    </multiselect>
                </div>
            </div>
            <div class="cl_content_item">
                <div class="omrs-input-group omrs-input-group-w">
                    <label class="omrs-input-underlined">
                        <input v-model="item.address"/>
                        <span class="omrs-input-label">Адрес</span>
                    </label>
                </div>
            </div>
            <div class="cl_content_item">
                <div class="omrs-input-group omrs-input-group-w">
                    <label class="omrs-input-underlined">
                        <input v-model="item.note"/>
                        <span class="omrs-input-label">Примечание</span>
                    </label>
                </div>
            </div>
            <div class="cl_content_item">
                <div class="omrs-input-group omrs-input-group-w">
                    <label class="omrs-input-underlined">
                        <input v-model="item.ownerFullName"/>
                        <span class="omrs-input-label">ФИО хозяина</span>
                    </label>
                </div>
            </div>
            <div class="cl_content_item">
                <div class="omrs-input-group omrs-input-group-w">
                    <label class="omrs-input-underlined">
                        <input v-model="item.ownerPhone"/>
                        <span class="omrs-input-label">Номер тел. хозяина</span>
                    </label>
                </div>
            </div>
            <div class="cl_content_item">
                <div class="omrs-input-group omrs-input-group-w">
                    <label class="omrs-input-underlined">
                        <input v-model="item.ownerAdditionalPhone"/>
                        <span class="omrs-input-label">Доп. номер тел. хозяина</span>
                    </label>
                </div>
            </div>
            <div class="cl_content_spec_d">
                <div class="omrs-input-group">
                    <label class="omrs-input-underlined">
                        <textarea style="height: 18vw;" v-model="item.description" required></textarea>
                        <span class="omrs-input-label">Описание</span>
                    </label>
                </div>
            </div>
            <div class="cl_content_spec_d" v-if="(this.$store.getters.getRole === 'ADMIN') || (this.$store.getters.getRole === 'HEAD' && isCreateProp === false)">
                <label for="tp" class="omrs-input-label">Выберите агента:</label>
                <div class="cl_mlselect">
                    <multiselect
                    id="tp"
                    v-model="item.realtorId"
                    :options="agents" 
                    track-by="id" label="fullName"  :searchable="true" :close-on-select="true" 
                    selectLabel=""
                    selectedLabel="Выбрано"
                    deselectLabel="Нажмите чтобы удалить"
                    placeholder="Выберите">
                        <template slot="singleLabel" slot-scope="{ usr }">
                            {{ usr.name }}
                        </template>
                        <template v-slot:noResult><span>Ничего не найдено</span></template>
                        <template v-slot:noOptions><span>Ничего не найдено</span></template>
                    </multiselect>
                </div>
            </div>
        </div>
        <div class="cl_content cl_content_double">
            <div class="cl_content_spec_d">
                <vue-multi-image-upload @data-image="onFileUpload" :max="20" :data-reset="componen" :image-size="10000000" :image-format="['image/jpeg', 'image/png', 'image/jpg']"/>
            </div>
        </div>
        <div class="cl_content cl_content_double">
            <div class="cl_content_spec_d">
                <div class="btnPart">
                    <button class="btn btn_white btn_resize" @click="clear" :disabled="isLoading">Очистить</button>
                </div>
                <div class="btnPart">
                    <button class="btn btn_yellow btn_resize" @click="createUpdate" :disabled="isLoading">
                        <span v-if="!isLoading">{{ isCreateProp === true ? 'Создать' : 'Сохранить' }}</span>
                        <span v-else class="btn-loading">
                            <span class="spinner"></span>
                            <span>{{ isCreateProp === true ? 'Создание...' : 'Сохранение...' }}</span>
                        </span>
                    </button>
                </div>
            </div>
        </div>
    </div>   
</template>

<style scoped>
.btn-loading {
    display: flex;
    align-items: center;
    justify-content: center;
    gap: 8px;
}

.spinner {
    width: 16px;
    height: 16px;
    border: 2px solid rgba(255, 255, 255, 0.3);
    border-top-color: white;
    border-radius: 50%;
    animation: spin 0.6s linear infinite;
}

@keyframes spin {
    to { transform: rotate(360deg); }
}

.btn:disabled {
    opacity: 0.7;
    cursor: not-allowed;
}
</style>

<script>
import ApartmentComplexService from '@/services/ApartmentComplexService';
import CommunicationService from '@/services/CommunicationService';
import DistrictService from '@/services/DistrictService';
import EnumService from '@/services/EnumService';
import RealEstateService from '@/services/RealEstateService';
import SeriesService from '@/services/SeriesService';
import UserService from '@/services/UserService';
import { VueMultiImageUpload } from '@zakerxa/vue-multiple-image-upload';
import Multiselect from 'vue-multiselect';

export default{
    data() {
        return {
            componen: {},
            images: [],
            agents: [],
            isLoading: false,
            item:{
                type: 'APARTMENT',
                roomsAmount:null,
                floor:null,
                floorAmount:null,
                area:null,
                price:null,
                handPrice:null,
                ownerFullName:'',
                ownerPhone:'',
                ownerAdditionalPhone:'',
                description:'',
                address: '',
                note: '',
                offerType:null,
                paymentType: null,
                documentType: null,
                communicationIds:[],
                state:null,
                furniture:null,
                seriesId: null,
                apartmentComplexId: null,
                subDistrictId:null,
                dealType:null,
                status:null,
                realtorId: null
            },
            offerTypes:[
                {
                    name:"Посредник",
                    value:"BROKER"
                },
                {
                    name:'Риелтор',
                    value:'REALTOR'
                },
                {
                    name:'Подрядчик',
                    value:'CONTRACTOR'
                },
                {
                    name:'Собственник',
                    value:'OWNER'
                }
            ],
            paymentTypes: [
                {
                    name:'Возможна рассрочка',
                    value:'INSTALLMENTS_POSSIBLE'
                },
                {
                    name:'Бартер на дом',
                    value:'HOME_BARTER'
                },
                {
                    name:'Бартер на квартиру',
                    value:'HOME_BARTER'
                },
                {
                    name:'Бартер на машину',
                    value:'CAR_BARTER'
                },
                {
                    name:'Наличка',
                    value:'CASH'
                }
            ],
            documentTypes:[
                {
                    name:'ДДУ',
                    value:'DDU'
                },
                {
                    name:'Тех. паспорт',
                    value:'TECH_PASSPORT'
                },
                {
                    name:'Договор купли-продажи',
                    value:'SALE_BUY_DEAL'
                },
                {
                    name: "Красная книга",
                    value: "RED_BOOK"
                },
                {
                    name: "Зеленая книга",
                    value: "GREEN_BOOK"
                }
            ],
            communications:[
                {
                    id: 1,
                    name: "Газ"
                },
                {
                    id: 2,
                    name: "Водопровод"
                }
            ],
            states:[
                {
                    name:'Сдан ПСО',
                    value:'PASSED_PSO'
                },
                {
                    name:'Строящиеся ПСО',
                    value:'UNDER_CONSTRUCTION_PSO'
                },
                {
                    name:'Евроремонт',
                    value:'EURO_REPAIR'
                },
                {
                    name: "Хорошее",
                    value: "GOOD"
                },
                {
                    name:'Среднее',
                    value:'MIDDLE'
                },
                {
                    name:'Без ремонта',
                    value:'NO_REPAIR'
                },
                {
                    name:'Дизайнерский',
                    value:'DESIGN'
                }
            ],
            furnitures:[
                {
                    name:'С мебелью',
                    value:'WITH_FURNITURE'
                },
                {
                    name:'Без мебели',
                    value:'WITHOUT_FURNITURE'
                },
                {
                    name:'С мебелью и техникой',
                    value:'WITH_FURNITURE_AND_TECHNIQUE'
                },
                {
                    name:'Частично с мебелью',
                    value:'WITH_FURNITURE_AND_TECHNIQUE'
                }
            ],
            seriesList: [],
            apartmentComplexes:[],
            districts:[],
            dealTypes:[
                {
                    name:'Продажа',
                    value: 'SALE'
                },
                {
                    name:'Аренда',
                    value: 'RENT'
                },
                {
                    name:'Купля',
                    value:'BUY'
                }
            ],
            statusList:[
                {
                    name: '',
                    value: 'USUAL'
                },
                {
                    name:'Срочный',
                    value:'URGENT'
                },
                {
                    name:'Выкупной',
                    value:'REDEMPTION'
                },
                {
                    name:'Эксклюзивный',
                    value:'EXCLUSIVE'
                },
                {
                    name:'Альтернативный',
                    value:'ALTERNATIVE'
                }
            ]
        }
    },
    props:{
        isCreateProp:{
            type: Boolean,
            required: true
        },
        realEstateProp:{
            type: Object,
            required: false
        },
        idProp:{
            type: undefined,
            required: false
        }
    },
    components:{
        Multiselect,
        VueMultiImageUpload
    },
    methods:{
        onFileUpload(e){
            let imgs = [];
            e.map(res => imgs.push(res));
            this.images = imgs;
        },
        clear(){
            this.item.floor = null;
            this.item.floorAmount = null;
            this.item.area = null;
            this.item.roomsAmount = null;
            this.item.seriesId = null;
            this.item.communicationIds = [];
            this.item.price = null;
            this.item.handPrice = null;
            this.item.paymentType = null;
            this.item.documentType = null;
            this.item.state = null;
            this.item.furniture = null;
            this.item.subDistrictId = null;
            this.item.dealType = null;
            this.item.apartmentComplexId = null;
            this.item.offerType = null;
            this.item.status = null;
            this.item.address = '';
            this.item.note = '';
            this.item.ownerFullName = '';
            this.item.description = '';
            this.item.ownerPhone = '';
            this.item.ownerAdditionalPhone = '';
            this.item.subDistrictId = null;
            this.item.realtorId = null;
        },
        createUpdate(){
            if(this.isLoading) return;
            
            this.isLoading = true;
            
            if(this.isCreateProp === true){
                RealEstateService.create(this.item, this.images, this.$store.getters.getToken)
                .then(response => {
                    this.$router.push('/');
                 })
                 .catch(error => {
                     if(error.response && error.response.data){
                         if(typeof error.response.data === 'string'){
                             alert(error.response.data);
                         } else {
                             alert(JSON.stringify(error.response.data));
                         }
                     } else {
                         alert('Произошла ошибка при создании недвижимости');
                     }
                 })
                 .finally(() => {
                     this.isLoading = false;
                 });
            }
            else{
                RealEstateService.update(this.idProp, this.item, this.images, this.$store.getters.getToken)
                .then(response => {
                     location.reload();
                 })
                 .catch(error => {
                     if(error.response && error.response.data){
                         if(typeof error.response.data === 'string'){
                             alert(error.response.data);
                         } else {
                             alert(JSON.stringify(error.response.data));
                         }
                     } else {
                         alert('Произошла ошибка при обновлении недвижимости');
                     }
                 })
                 .finally(() => {
                     this.isLoading = false;
                 });
            }
        }
    },
    created(){
        UserService.getAllAgentsList()
        .then(response => {
            this.agents = response.data;
            if((this.$store.getters.getRole === 'ADMIN' || this.$store.getters.getRole === 'HEAD') && this.isCreateProp === false){
                const userId = this.realEstateProp.shortInfo.realtor.id;
                this.item.realtorId = UserService.findUserByIdForSelect(userId, this.agents);
            }
        })
        .catch(error => {
            console.log(error);
        });
        
        DistrictService.getAll(this.$store.getters.getToken)
        .then(respone => {
            this.districts = respone.data;
            if(this.isCreateProp === false){
                const subDistrictId = this.realEstateProp.subDistrictId;
                this.item.subDistrictId = DistrictService.findSubDistrictByIdForSelect(subDistrictId, this.districts);
            }
        })
        .catch(error => {
            console.log(error);
        });

        CommunicationService.getAll(this.$store.getters.getToken)
        .then(response => {
            this.communications = response.data;
            if(this.isCreateProp === false){
                const communicationIds = CommunicationService.getCommunicationIdFromRealEstateCommunications(this.realEstateProp.realEstateCommunicationDTOS);
                this.item.communicationIds = CommunicationService.findCommunicationsByIdForSelect(communicationIds, this.communications);
            }
        })
        .catch(error => {
            console.log(error)
        });

        ApartmentComplexService.getAll(this.$store.getters.getToken)
        .then(response => {
            this.apartmentComplexes = response.data;
            if(this.isCreateProp === false){
                const apartmentComplexId = this.realEstateProp.apartmentComplexId;
                this.item.apartmentComplexId = ApartmentComplexService.findApartmentComplexByIdForSelect(apartmentComplexId, this.apartmentComplexes);
            }
        })
        .catch(error => {
            console.log(error);
        });

        SeriesService.getAll(this.$store.getters.getToken)
        .then(response => {
            this.seriesList = response.data;
            if(this.isCreateProp === false){
                const seriesId = this.realEstateProp.seriesId;
                this.item.seriesId = SeriesService.findSeriesByIdForSelect(seriesId, this.seriesList);
            }
        })
        .catch(error => {
            console.log(error);
        });

        if(this.isCreateProp === false){
            this.item.floor = this.realEstateProp.floor;
            this.item.floorAmount = this.realEstateProp.floorAmount;
            this.item.area = this.realEstateProp.area;
            this.item.roomsAmount = this.realEstateProp.roomsAmount;
            this.item.price = this.realEstateProp.price;
            this.item.handPrice = this.realEstateProp.handPrice;
            this.item.address = this.realEstateProp.address;
            this.item.note = this.realEstateProp.note;
            this.item.ownerFullName = this.realEstateProp.ownerFullName;
            this.item.description = this.realEstateProp.description;
            this.item.ownerPhone = this.realEstateProp.ownerPhone;
            this.item.ownerAdditionalPhone = this.realEstateProp.ownerAdditionalPhone;
            this.item.dealType = EnumService.findFromEnum(this.realEstateProp.dealType, this.dealTypes);
            this.item.paymentType = EnumService.findFromEnum(this.realEstateProp.paymentType, this.paymentTypes);
            this.item.documentType = EnumService.findFromEnum(this.realEstateProp.documentType, this.documentTypes);
            this.item.state = EnumService.findFromEnum(this.realEstateProp.state, this.states);;
            this.item.furniture = EnumService.findFromEnum(this.realEstateProp.furniture, this.furnitures);
            this.item.offerType = EnumService.findFromEnum(this.realEstateProp.offerType, this.offerTypes);
            this.item.status = EnumService.findFromEnum(this.realEstateProp.status, this.statusList);
        }
    }

}
</script>