<template>
    <!-- Кнопка назад -->
    <div class="back__button__container" v-if="!isLoading">
        <button class="back__button" @click="goBack">
            <svg width="24" height="24" viewBox="0 0 24 24" fill="none" xmlns="http://www.w3.org/2000/svg">
                <path d="M15 18L9 12L15 6" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"/>
            </svg>
            Назад
        </button>
    </div>

    <!-- Индикатор загрузки -->
    <div class="offer__loading" v-if="isLoading">
        <div class="spinner"></div>
        <p class="loading-text">Загрузка данных...</p>
    </div>

    <div class="show__list__background" v-show="show_list" @click.self="show_list = !show_list">
        <div class="show__list__modal">
            <svg @click="show_list = false" width="124" height="166" viewBox="0 0 124 166" fill="none" class="show__list__modal__close" xmlns="http://www.w3.org/2000/svg">
                <g clip-path="url(#clip0_11_4393)">
                <path d="M121.616 27.2872C125.265 22.8955 124.684 16.3726 120.292 12.7236C115.901 9.07466 109.378 9.65591 105.729 14.0476L62.0059 66.5215L18.283 14.0476C14.634 9.65591 8.11112 9.07466 3.71945 12.7236C-0.672218 16.3726 -1.25347 22.8955 2.39549 27.2872L48.5403 82.6674L2.39549 138.048C-1.25347 142.439 -0.672218 148.962 3.71945 152.611C8.11112 156.26 14.634 155.679 18.283 151.287L62.0059 98.8132L105.729 151.287C109.378 155.679 115.901 156.26 120.292 152.611C124.684 148.962 125.265 142.439 121.616 138.048L75.4715 82.6674L121.616 27.2872Z" fill="black"/>
                </g>
                <defs>
                <clipPath id="clip0_11_4393">
                <rect width="124" height="165.333" fill="white"/>
                </clipPath>
                </defs>
            </svg>

            <h2>История изменений</h2>

            <div class="show__list__modal__content" v-if="realEstate && realEstate.histories">
                <table class="table">
                    <thead>
                        <tr>
                            <th>Старые значения</th>
                            <th>Новые значения</th>
                            <th>Дата и время</th>
                            <th>Действие</th>
                        </tr>
                    </thead>
                    <tbody>
                        <tr v-for="history, index in realEstate.histories" :key="index">
                            <td>{{ history.oldData }}</td>
                            <td>{{ history.newData }}</td>
                            <td>{{ history.dateTime}}</td>
                            <td>{{ history.action }}</td>
                        </tr>
                    </tbody>
                </table>
            </div>
        </div>
    </div>

    <div class="__container" v-if="realEstate && !isLoading">
        <div class="item__grid">


            <div class="item__images__block__relative">
                <div class="item__images__block">
                    <carousel :items-to-show="1" v-model="indexRef" :wrap-around="true">
                        <slide v-for="url, key in img_urls" :key="key">
                            <div class="item__main__img" :style="{ backgroundImage: getUrl(url) }" @click="visibleRef = true">
                            </div>
                        </slide>
                        <template #addons>
                        <navigation />
                        <pagination />
                        </template>
                    </carousel>

                    <carousel
                        :items-to-show="6"
                        :wrap-around="true"
                        v-model="indexRef"
                        ref="carousel"
                        :mouse-drag="true"
                    >
                        <slide v-for="url, key in img_urls" :key="key">
                            <div class="item__under__img" :style="`background-image: ${ getUrl(url) }`" @click="indexRef = key">
                                
                            </div>                    
                        </slide>
                    </carousel>
                </div>
            </div>
            

            <div class="item__content">
                <div style="display: flex; justify-content: space-between;">
                    <button class="button-80 redact_button" role="button" v-if="realEstate.histories" @click="show_list = true">История изменений</button>

                    <div v-if="this.$store.getters.getToken" style="display: flex; gap: 8px; padding-bottom:10px">
                        <svg v-if="realEstate.handPrice" @click="resumeById(realEstate.id)" class="offer__resume__icon" width="24" height="24" viewBox="0 0 24 24" xmlns="http://www.w3.org/2000/svg" style="cursor: pointer;">
                            <path fill-rule="evenodd" clip-rule="evenodd" d="M19.0858 6.05389C17.4883 4.15005 14.6499 3.90172 12.7461 5.49923L9.1074 8.55248L5.46868 11.6057C3.56485 13.2032 3.31651 16.0416 4.91403 17.9455C6.51154 19.8493 9.34993 20.0976 11.2538 18.5001L18.5312 12.3936C20.435 10.7961 20.6834 7.95773 19.0858 6.05389ZM11.7819 4.35016C14.3204 2.22015 18.1049 2.55125 20.2349 5.08971C22.365 7.62817 22.0338 11.4127 19.4953 13.5427L12.218 19.6492C9.6795 21.7792 5.89498 21.4481 3.76496 18.9096C1.63495 16.3712 1.96605 12.5867 4.5045 10.4567L11.7819 4.35016Z" fill="white"/>
                            <path fill-rule="evenodd" clip-rule="evenodd" d="M9.36217 10.3561C9.67948 10.0899 10.1525 10.1313 10.4188 10.4486L13.2876 13.8675C13.5538 14.1849 13.5125 14.6579 13.1951 14.9242C12.8778 15.1904 12.4048 15.149 12.1385 14.8317L9.26972 11.4128C9.00347 11.0955 9.04486 10.6224 9.36217 10.3561Z" fill="#white"/>
                        </svg>

                        <svg v-if="realEstate.handPrice" @click="$router.push('/real-estate/update/' + realEstate.id)" class="offer__update__icon" width="154" height="154" viewBox="0 0 154 154" fill="none" xmlns="http://www.w3.org/2000/svg" style="cursor: pointer;">
                            <path d="M120.488 70.057L123.666 66.8789L114.132 57.3445L96.6663 39.8789L87.1319 30.3445L83.9538 33.5227L77.5975 39.8789L21.5725 95.9039C18.6475 98.8289 16.51 102.457 15.3288 106.423L5.37252 140.285C4.66939 142.648 5.31627 145.207 7.08814 146.951C8.86002 148.695 11.3913 149.341 13.7538 148.666L47.5881 138.71C51.5538 137.529 55.1819 135.391 58.1069 132.466L114.132 76.4414L120.488 70.057ZM50.0913 117.42L47.5319 123.804C46.4069 124.676 45.1413 125.323 43.7913 125.745L21.7975 132.213L28.2663 110.248C28.66 108.87 29.335 107.604 30.2069 106.507L36.5913 103.948V112.948C36.5913 115.423 38.6163 117.448 41.0913 117.448H50.0913V117.42ZM107.101 10.3477L103.051 14.4258L96.6944 20.782L93.4882 23.9602L103.023 33.4945L120.488 50.9602L130.023 60.4945L133.201 57.3164L139.557 50.9602L143.635 46.882C150.666 39.8508 150.666 28.4602 143.635 21.4289L132.582 10.3477C125.551 3.31641 114.16 3.31641 107.129 10.3477H107.101ZM93.7694 57.5977L53.2694 98.0977C51.5256 99.8414 48.6569 99.8414 46.9131 98.0977C45.1694 96.3539 45.1694 93.4852 46.9131 91.7414L87.4132 51.2414C89.1569 49.4977 92.0257 49.4977 93.7694 51.2414C95.5132 52.9852 95.5132 55.8539 93.7694 57.5977V57.5977Z"/>
                        </svg>

                        <svg v-if="realEstate.handPrice" @click="deleteById(realEstate.id)" class="offer__delete__icon" width="154" height="154" viewBox="0 0 154 154" fill="none" xmlns="http://www.w3.org/2000/svg" style="cursor: pointer;">
                            <path d="M50.4393 5.72388L48.2857 10.0011H19.5714C14.2772 10.0011 10 14.2783 10 19.5725C10 24.8667 14.2772 29.144 19.5714 29.144H134.429C139.723 29.144 144 24.8667 144 19.5725C144 14.2783 139.723 10.0011 134.429 10.0011H105.714L103.561 5.72388C101.946 2.46362 98.6254 0.429688 95.0063 0.429688H58.9937C55.3746 0.429688 52.0545 2.46362 50.4393 5.72388V5.72388ZM134.429 38.7154H19.5714L25.9125 140.113C26.3911 147.68 32.6723 153.573 40.2397 153.573H113.76C121.328 153.573 127.609 147.68 128.087 140.113L134.429 38.7154Z"/>
                        </svg>
                    </div>
                </div>
                <h2 class="item__title">Агент</h2>
                <div class="item__content__punkt">
                    <span class="item__content__punkt__l">ФИО</span>
                    <span class="item__content__punkt__r">{{ realEstate.shortInfo.realtor.fullName }}</span>
                </div>
                <div class="item__content__punkt">
                    <span class="item__content__punkt__l">Номер телефона</span>
                    <span class="item__content__punkt__r">{{ realEstate.shortInfo.realtor.phone }}</span>
                </div>

                <div class="item__content__share">
                    <a :href="'tel:' + realEstate.shortInfo.realtor.phone" class="button-80 call_button" role="button">
                        <svg width="144" height="144" viewBox="0 0 144 144" fill="none" xmlns="http://www.w3.org/2000/svg" class="call_icon">
                            <g clip-path="url(#clip0_314_14)">
                            <path d="M46.3781 6.92119C44.2125 1.68994 38.5031 -1.09444 33.0469 0.396185L8.29688 7.14619C3.40313 8.49619 0 12.9399 0 18.0024C0 87.5837 56.4188 144.002 126 144.002C131.062 144.002 135.506 140.599 136.856 135.706L143.606 110.956C145.097 105.499 142.312 99.7899 137.081 97.6243L110.081 86.3743C105.497 84.4618 100.181 85.7837 97.0594 89.6368L85.6969 103.502C65.8969 94.1368 49.8656 78.1056 40.5 58.3056L54.3656 46.9712C58.2188 43.8212 59.5406 38.5337 57.6281 33.9493L46.3781 6.94931V6.92119Z"/>
                            </g>
                            <defs>
                            <clipPath id="clip0_314_14">
                            <rect width="144" height="144" fill="white"/>
                            </clipPath>
                            </defs>
                        </svg>
                        Позвонить
                    </a>
                    <a :href="`https://api.whatsapp.com/send?phone=${realEstate.shortInfo.realtor.phone}&text=Здравствуйте, меня интересует ${realEstate.shortInfo.info}, id: ${realEstate.id} ${baseUrl}/offer/${realEstate.id}`" class="button-80 whats_app_button" role="button">
                        <svg width="120" height="120" viewBox="0 0 120 120" fill="none" xmlns="http://www.w3.org/2000/svg" class="whats_app_icon">
                            <path d="M41.3159 31.0191C42.4137 31.0485 43.6307 31.1079 44.7887 33.6782C45.5565 35.3892 46.85 38.5392 47.9037 41.1052C48.7236 43.102 49.3983 44.7451 49.5671 45.0814C49.9529 45.8494 50.1904 46.7356 49.6858 47.7693C49.6263 47.8913 49.5702 48.0079 49.5161 48.1202C49.1113 48.9602 48.8233 49.5579 48.1426 50.3396C47.8628 50.6609 47.5712 51.0131 47.2808 51.3642C46.7699 51.9815 46.2624 52.5948 45.8273 53.0281C45.0557 53.7956 44.254 54.6235 45.1444 56.1594C46.0353 57.6954 49.1517 62.7472 53.7523 66.8241C58.6983 71.2274 62.9992 73.083 65.1732 74.0211C65.5953 74.2032 65.9372 74.3507 66.1881 74.4756C67.7319 75.2436 68.6518 75.1254 69.5421 74.0916C70.433 73.0573 73.4006 69.6008 74.4398 68.0648C75.4489 66.5288 76.4876 66.7652 77.9125 67.2968C79.337 67.8284 86.9353 71.5507 88.4785 72.3187C88.7836 72.4706 89.0689 72.6074 89.3334 72.7343C90.4072 73.2492 91.1371 73.5992 91.4467 74.121C91.8325 74.7708 91.8325 77.8433 90.5563 81.4474C89.2506 85.0515 82.958 88.5079 80.1086 88.7737C79.8388 88.7992 79.5704 88.8316 79.294 88.8651C76.6828 89.1809 73.368 89.5819 61.558 84.9333C47.0057 79.2107 37.3996 65.0124 35.4574 62.1418C35.3041 61.9152 35.1986 61.7592 35.1421 61.6835L35.1092 61.6395C34.2256 60.4572 28.8199 53.224 28.8199 45.7611C28.8199 38.6209 32.3373 34.9036 33.9416 33.208C34.0433 33.1006 34.1373 33.0012 34.2222 32.9097C35.6466 31.3737 37.3091 30.9897 38.3478 30.9897C39.3869 30.9897 40.4256 30.9897 41.3159 31.0191Z"/>
                            <path fill-rule="evenodd" clip-rule="evenodd" d="M1.10533 115.989C0.614425 117.77 2.23736 119.415 4.02565 118.948L31.6697 111.728C40.3958 116.454 50.2202 118.965 60.2231 118.965H60.2526C93.1685 118.965 120 92.2889 120 59.4976C120 43.6041 113.796 28.6556 102.518 17.4295C91.2395 6.20379 76.2504 0 60.2521 0C27.3367 0 0.504887 26.6763 0.504887 59.4681C0.501146 69.9 3.25465 80.1492 8.48899 89.187L1.10533 115.989ZM17.1657 91.5774C17.8067 89.2509 17.4865 86.7646 16.2771 84.6764C11.8362 77.0086 9.50171 68.3129 9.50489 59.4681C9.50489 31.6895 32.2645 9 60.2521 9C73.8715 9 86.5777 14.2619 96.169 23.8083C105.749 33.3442 111 45.9966 111 59.4976C111 87.2756 88.2408 109.965 60.2526 109.965H60.2231C51.7239 109.965 43.372 107.831 35.9562 103.814C33.9491 102.727 31.6038 102.443 29.3952 103.02L12.8208 107.349L17.1657 91.5774Z"/>
                        </svg>
                        Написать
                    </a>
                    
                    <a style="cursor: pointer;" @click="share(realEstate.id, realEstate.shortInfo.info, realEstate.price, realEstate.shortInfo.realtor.phone)" class="button-80 share_button" role="button">
                        <svg width="92" height="94" viewBox="0 0 92 94" fill="none" xmlns="http://www.w3.org/2000/svg" class="share_icon">
                            <path fill-rule="evenodd" clip-rule="evenodd" d="M56.6875 16.125C56.6875 7.5991 63.5991 0.6875 72.125 0.6875C80.6509 0.6875 87.5625 7.5991 87.5625 16.125C87.5625 24.6509 80.6509 31.5625 72.125 31.5625C67.5668 31.5625 63.47 29.5869 60.6441 26.4453L47.7369 33.4856L33.2945 41.7385C34.5787 43.9904 35.3125 46.597 35.3125 49.375C35.3125 50.7827 35.1241 52.1463 34.7711 53.4421L60.6441 67.5547C63.47 64.4131 67.5668 62.4375 72.125 62.4375C80.6509 62.4375 87.5625 69.3491 87.5625 77.875C87.5625 86.4009 80.6509 93.3125 72.125 93.3125C63.5991 93.3125 56.6875 86.4009 56.6875 77.875C56.6875 76.4673 56.8759 75.1036 57.2289 73.8078L31.3559 59.6953C28.5301 62.8369 24.4332 64.8125 19.875 64.8125C11.3491 64.8125 4.4375 57.9009 4.4375 49.375C4.4375 40.8491 11.3491 33.9375 19.875 33.9375C22.9657 33.9375 25.8443 34.8458 28.2584 36.41L44.2632 27.2644L57.2289 20.1922C56.8759 18.8964 56.6875 17.5327 56.6875 16.125ZM72.125 7.8125C67.5341 7.8125 63.8125 11.5341 63.8125 16.125C63.8125 20.7159 67.5341 24.4375 72.125 24.4375C76.7159 24.4375 80.4375 20.7159 80.4375 16.125C80.4375 11.5341 76.7159 7.8125 72.125 7.8125ZM19.875 41.0625C15.2841 41.0625 11.5625 44.7841 11.5625 49.375C11.5625 53.9659 15.2841 57.6875 19.875 57.6875C24.4659 57.6875 28.1875 53.9659 28.1875 49.375C28.1875 44.7841 24.4659 41.0625 19.875 41.0625ZM63.8125 77.875C63.8125 73.2841 67.5341 69.5625 72.125 69.5625C76.7159 69.5625 80.4375 73.2841 80.4375 77.875C80.4375 82.4659 76.7159 86.1875 72.125 86.1875C67.5341 86.1875 63.8125 82.4659 63.8125 77.875Z"/>
                        </svg>
                    </a>


                </div>

                <h2 class="item__title">О недвижимости</h2>

                <div class="item__description">
                    <span style="color: #666666;">Описание:</span> {{ realEstate.description }}
                </div>

                <div class="item__content__punkt">
                    <span class="item__content__punkt__l">ID объекта</span>
                    <span class="item__content__punkt__r">{{ realEstate.id }}</span>
                </div>
                <div class="item__content__punkt">
                    <span class="item__content__punkt__l">Тип недвижимости</span>
                    <span class="item__content__punkt__r">{{ realEstate.type }}</span>
                </div>
                <div class="item__content__punkt">
                    <span class="item__content__punkt__l">Количество комнат</span>
                    <span class="item__content__punkt__r">{{ realEstate.roomsAmount }}</span>
                </div>
                <div class="item__content__punkt">
                    <span class="item__content__punkt__l">Этаж</span>
                    <span class="item__content__punkt__r">{{ realEstate.floor + '/' + realEstate.floorAmount}}</span>
                </div>
                <div class="item__content__punkt">
                    <span class="item__content__punkt__l">Цена</span>
                    <span class="item__content__punkt__r">${{ realEstate.price }}</span>
                </div>
                <div class="item__content__punkt" v-if="realEstate.handPrice">
                    <span class="item__content__punkt__l">Цена на руку</span>
                    <span class="item__content__punkt__r">${{ realEstate.handPrice }}</span>
                </div>
                <div class="item__content__punkt" v-if="realEstate.paymentType">
                    <span class="item__content__punkt__l">Оплата</span>
                    <span class="item__content__punkt__r">{{ realEstate.paymentType }}</span>
                </div>
                <div class="item__content__punkt" v-if="realEstate.area">
                    <span class="item__content__punkt__l">Площадь</span>
                    <span class="item__content__punkt__r">{{ realEstate.area }} м²</span>
                </div>
                <div class="item__content__punkt" v-if="realEstate.plotArea">
                    <span class="item__content__punkt__l">Площадь участка</span>
                    <span class="item__content__punkt__r">{{ realEstate.plotArea }} м²</span>
                </div>
                <div class="item__content__punkt" v-if="realEstate.series">
                    <span class="item__content__punkt__l">Серия</span>
                    <span class="item__content__punkt__r">{{ realEstate.series }}</span>
                </div>
                <div class="item__content__punkt" v-if="realEstate.apartmentComplexName">
                    <span class="item__content__punkt__l">ЖК</span>
                    <span class="item__content__punkt__r">{{ realEstate.apartmentComplexName }}</span>
                </div>
                <div class="item__content__punkt" v-if="realEstate.commercialRealEstateType">
                    <span class="item__content__punkt__l">Тип коммерческой недвижимости</span>
                    <span class="item__content__punkt__r">{{ realEstate.commercialRealEstateType }}</span>
                </div>
                <div class="item__content__punkt" v-if="realEstate.furniture">
                    <span class="item__content__punkt__l">Мебель</span>
                    <span class="item__content__punkt__r">{{ realEstate.furniture }}</span>
                </div>
                <div class="item__content__punkt" v-if="realEstate.realEstateCommunicationDTOS">
                    <span class="item__content__punkt__l">Коммуникации</span>
                    <span class="item__content__punkt__r"><span v-for="rec, index in realEstate.realEstateCommunicationDTOS" :key="index">{{ index < realEstate.realEstateCommunicationDTOS.length - 1 ? rec.communicationName + ', ' : rec.communicationName }}</span></span>
                </div>
                <div class="item__content__punkt">
                    <span class="item__content__punkt__l">Состояние</span>
                    <span class="item__content__punkt__r">{{ realEstate.state }}</span>
                </div>
                <div class="item__content__punkt">
                    <span class="item__content__punkt__l">Статус</span>
                    <span class="item__content__punkt__r">{{ realEstate.status }}</span>
                </div>
                <div class="item__content__punkt">
                    <span class="item__content__punkt__l">Тип сделки</span>
                    <span class="item__content__punkt__r">{{ realEstate.dealType }}</span>
                </div>
                <div class="item__content__punkt" v-if="realEstate.documentType">
                    <span class="item__content__punkt__l">Документ</span>
                    <span class="item__content__punkt__r">{{ realEstate.documentType }}</span>
                </div>
                <div class="item__content__punkt" v-if="realEstate.offerType">
                    <span class="item__content__punkt__l">Тип предложения</span>
                    <span class="item__content__punkt__r">{{ realEstate.offerType }}</span>
                </div>
                <div class="item__content__punkt">
                    <span class="item__content__punkt__l">Район</span>
                    <span class="item__content__punkt__r">{{ realEstate.districtName + ', ' + realEstate.subDistrictName }}</span>
                </div>
                <div class="item__content__punkt">
                    <span class="item__content__punkt__l">Адрес</span>
                    <span class="item__content__punkt__r">{{ realEstate.address }}</span>
                </div>
                <div class="item__content__punkt" v-if="realEstate.note">
                    <span class="item__content__punkt__l">Примечание</span>
                    <span class="item__content__punkt__r">{{ realEstate.note }}</span>
                </div>
                <div class="item__content__punkt" v-if="realEstate.ownerFullName">
                    <span class="item__content__punkt__l">ФИО хозяина</span>
                    <span class="item__content__punkt__r">{{ realEstate.ownerFullName }}</span>
                </div>
                <div class="item__content__punkt" v-if="realEstate.ownerPhone">
                    <span class="item__content__punkt__l">Номер тел. хозяина</span>
                    <span class="item__content__punkt__r">{{ realEstate.ownerPhone }}</span>
                </div>
                <div class="item__content__punkt" v-if="realEstate.ownerPhone">
                    <span class="item__content__punkt__l">Дополнительный номер тел. хозяина</span>
                    <span class="item__content__punkt__r">{{ realEstate.ownerAdditionalPhone }}</span>
                </div>

            </div>


        </div>

    </div>

    <vue-easy-lightbox :visible="visibleRef" :imgs="img_urls" :index="indexRef" @hide="visibleRef = false"></vue-easy-lightbox>
</template>

<script>
import 'vue-easy-lightbox/dist/external-css/vue-easy-lightbox.css';
import 'vue3-carousel/dist/carousel.css';

import RealEstateService from '@/services/RealEstateService';
import VueEasyLightbox from 'vue-easy-lightbox/dist/external-css/vue-easy-lightbox.esm.min.js';
import { Carousel, Navigation, Pagination, Slide } from 'vue3-carousel';


export default {
  name: 'App',
  components: {
    Carousel,
    Slide,
    Pagination,
    Navigation,
    VueEasyLightbox
  },
  data() {
    return {
        baseUrl: window.location.origin,
        isMenuOpen: false,
        realEstate: null,
        img_urls: [],
        visibleRef: false,
        indexRef: 0,
        show_list: false,
        isShowModal:false,
        isLoading: true
    }
  },
  methods:{
    goBack() {
        this.$router.go(-1);
    },
    close(){
        this.isShowModal = false;
    },
    callModal(){
        this.isShowModal = true;
    },
    resumeById(id){
        RealEstateService.resumeById(id, this.$store.getters.getToken)
        .then(response => {
            alert(response.data);
            location.reload();
        })
        .catch(error => {
            alert(error.response.data);
        })
    },
    deleteById(id){
        let flag = confirm("Вы действительно хотите удалить недвижимость?");
        if(flag === true){
            RealEstateService.deleteById(id, this.$store.getters.getToken)
            .then(response => {
                alert(response.data);
                location.reload();
            })
            .catch(error => {
                alert(error.response.data)
            })
        }
    },
    share(id, info, price, phone) {
        if (navigator.share) {
            navigator.share({
            title: '',
            text: `ID: ${id}\nОписание: ${info}\nЦена: ${price}\nНомер агента: ${phone}`,
            url: `${this.baseUrl}/offer/${id}`,
        })
            .then(() => console.log('Удалось поделиться'))
            .catch((error) => console.log('Не удалось поделиться', error));
        }
    },
    toggleMenu() {
        this.isMenuOpen = !this.isMenuOpen;
    },
    getUrl(url) {
        return 'url("' + url.replace(' ', '%20') + '")';
    }
  },
  created(){
    window.scrollTo(0, 0);
    this.isLoading = true;
    const id = this.$route.params.id;
    if(this.$store.getters.getToken){
        RealEstateService.getByIdSpec(id, this.$store.getters.getToken)
        .then(response => {
            this.realEstate = response.data;
            if(this.realEstate.realEstateImageDTOS){
                this.realEstate.realEstateImageDTOS.forEach(rei => {
                    this.img_urls.push('/api/real-estate/img' + rei.src.replace(' ', '%20'));
                });
            }
        })
        .catch(error => {
            this.$router.push('/not-found');
            return;
        })
        .finally(() => {
            this.isLoading = false;
        });
    }
    else{
        RealEstateService.getById(id)
        .then(response => {
            this.realEstate = response.data;
            if(this.realEstate.realEstateImageDTOS){
                this.realEstate.realEstateImageDTOS.forEach(rei => {
                    this.img_urls.push('/api/real-estate/img' + rei.src.replace(' ', '%20'));
                });
            }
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

<style>
.back__button__container {
  max-width: 1200px;
  margin: 0 auto;
  padding: 20px;
}

.back__button {
  display: flex;
  align-items: center;
  gap: 8px;
  background: #fff;
  border: 2px solid #e0e0e0;
  border-radius: 8px;
  padding: 10px 20px;
  font-family: 'Calibri', sans-serif;
  font-size: 16px;
  font-weight: 600;
  color: #333;
  cursor: pointer;
  transition: all 0.3s ease;
}

.back__button:hover {
  background-color: #f5f5f5;
  border-color: #3498db;
  color: #3498db;
  transform: translateX(-5px);
}

.back__button svg {
  width: 20px;
  height: 20px;
}

.offer__loading {
  width: 100%;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 100px 20px;
  gap: 20px;
  min-height: 400px;
}

.offer__loading .spinner {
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

.offer__loading .loading-text {
  margin: 0;
  font-size: 18px;
  font-weight: 500;
  color: #666;
  font-family: 'Poppins', sans-serif;
}

.menu-icon {
  cursor: pointer;
}

.menu {
    display: none;
  position: absolute;
  background-color: white;
  border: 1px solid black;
  list-style: none;
  padding: 0;
}

.menuVisible {
  display: block;
}


.carousel__prev,
.carousel__next {
	color: #f1f1f1;
}

.carousel__pagination-button::after {
    background-color: #666666;
} 

.carousel__pagination-button:hover::after {
    background-color: #999999;
} 

.carousel__pagination-button.carousel__pagination-button--active::after {
    background-color: #f1f1f1;
}


/* CSS */
.button-80 {
  background: #fff;
  backface-visibility: hidden;
  border-radius: 50px;
  border-style: solid;
  border-width: .125rem;
  box-sizing: border-box;
  color: #212121;
  cursor: pointer;
  display: flex;
  font-family: 'Calibri', sans-serif;
  font-size: 18px;
  font-weight: 700;
  letter-spacing: -.01em;
  line-height: 1.3;
  padding: .600rem 1.125rem;
  position: relative;
  text-align: left;
  text-decoration: none;
  transform: translateZ(0) scale(1);
  transition: transform .2s;
  user-select: none;
  -webkit-user-select: none;
  touch-action: manipulation;
  justify-content: center;
  align-items: center;
}


.button-80.share_button {
  border-radius: 5px;
  margin-left: auto;
}

.button-80:not(:disabled):hover {
  transform: scale(1.05);
  background-color: #0468ff;
  color: #f1f1f1;
}

.button-80.whats_app_button:not(:disabled):hover {
  transform: scale(1.05);
  background-color: #25D366;
  color: #f1f1f1;
}

.button-80.share_button:not(:disabled):hover {
  transform: scale(1.05);
  background-image: linear-gradient(92.83deg, #ff9900 0, #ff7426 100%);
  color: #f1f1f1;
}

.button-80.redact_button:not(:disabled):hover {
  transform: scale(1.05);
  background-image: linear-gradient(92.83deg, #ff9900 0, #ff7426 100%);
  color: #f1f1f1;
}

.button-80:not(:disabled):hover .call_icon {
  fill: #f1f1f1;
}

.button-80:not(:disabled):hover .whats_app_icon {
  fill: #f1f1f1;
}

.button-80:not(:disabled):hover .share_icon {
  fill: #f1f1f1;
}

.button-80:not(:disabled):hover:active {
  transform: scale(1.05) translateY(.125rem);
}

.button-80:focus {
  outline: 0 solid transparent;
}

.button-80:focus:before {
  content: "";
  left: calc(-1*.375rem);
  pointer-events: none;
  position: absolute;
  top: calc(-1*.375rem);
  transition: border-radius;
  user-select: none;
}

.button-80:focus:not(:focus-visible) {
  outline: 0 solid transparent;
}

.button-80:focus:not(:focus-visible):before {
  border-width: 0;
}

.button-80:not(:disabled):active {
  transform: translateY(.125rem);
}

</style>