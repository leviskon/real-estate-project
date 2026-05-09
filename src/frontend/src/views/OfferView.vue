<template>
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
                    <a :href="'tel:' + realEstate.shortInfo.realtor.phone" class="contact__button call__button" role="button">
                        <svg width="24" height="24" viewBox="0 0 24 24" fill="none" xmlns="http://www.w3.org/2000/svg" class="button__icon">
                            <path d="M7.72974 3.11518C7.40349 1.28165 5.73052 0.0183105 3.83974 0.351561L1.38307 0.857228C0.567407 1.01606 0 1.72356 0 2.55523C0 14.5969 9.40307 24 21.4447 24C22.2764 24 22.9839 23.4326 23.1427 22.6169L23.6484 20.1603C23.9816 18.2695 22.7183 16.5965 20.8847 16.2703L18.3472 15.8295C16.7495 15.5436 15.1364 16.2973 14.3431 17.6728L14.2828 17.7836C10.9828 15.6895 8.31057 13.0176 6.21641 9.71773L6.32724 9.65731C7.70307 8.86398 8.45641 7.25065 8.17057 5.65315L7.72974 3.11565V3.11518Z" fill="currentColor"/>
                        </svg>
                        <span>Позвонить</span>
                    </a>
                    
                    <a :href="`https://api.whatsapp.com/send?phone=${realEstate.shortInfo.realtor.phone}&text=Здравствуйте, меня интересует ${realEstate.shortInfo.info}, id: ${realEstate.id} ${baseUrl}/offer/${realEstate.id}`" class="contact__button whatsapp__button" role="button">
                        <svg width="24" height="24" viewBox="0 0 24 24" fill="none" xmlns="http://www.w3.org/2000/svg" class="button__icon">
                            <path d="M8.88583 7.16985C9.06879 7.17475 9.27163 7.18465 9.46461 7.61303C9.59259 7.89821 9.80817 8.42321 9.98378 8.85087C10.1204 9.18366 10.2329 9.45751 10.261 9.51356C10.3253 9.64156 10.3649 9.78926 10.2808 9.96156C10.2709 9.98188 10.2615 10.0013 10.2525 10.02C10.1851 10.16 10.137 10.2597 10.0236 10.3899C9.97696 10.4435 9.92837 10.5022 9.87996 10.5607C9.79482 10.6636 9.71023 10.7658 9.63772 10.838C9.50912 10.9659 9.37551 11.1039 9.5239 11.3599C9.67238 11.6159 10.1918 12.4579 10.9586 13.1373C11.7829 13.8712 12.4997 14.1805 12.862 14.3368C12.9324 14.3672 12.9894 14.3918 13.0312 14.4126C13.2885 14.5406 13.4418 14.5209 13.5902 14.3486C13.7387 14.1762 14.2333 13.6001 14.4065 13.3441C14.5747 13.0881 14.7478 13.1275 14.9853 13.2161C15.2227 13.3047 16.4891 13.9251 16.7463 14.0531C16.7971 14.0784 16.8447 14.1012 16.8887 14.1224C17.0677 14.2082 17.1894 14.2665 17.2409 14.3535C17.3052 14.4618 17.3052 14.9739 17.0926 15.5746C16.8749 16.1752 15.8262 16.7513 15.3513 16.7956C15.3063 16.7999 15.2616 16.8053 15.2155 16.8108C14.7803 16.8635 14.2278 16.9303 12.2595 16.1555C9.83412 15.2018 8.2331 12.8354 7.90941 12.357C7.88386 12.3192 7.86626 12.2932 7.85685 12.2806L7.85138 12.2733C7.70411 12.0762 6.80316 10.8707 6.80316 9.62685C6.80316 8.43682 7.38938 7.81726 7.65677 7.53467C7.67372 7.51676 7.68938 7.50021 7.70354 7.48494C7.94094 7.22895 8.21802 7.16495 8.39113 7.16495C8.56433 7.16495 8.73744 7.16495 8.88583 7.16985Z" fill="currentColor"/>
                            <path fill-rule="evenodd" clip-rule="evenodd" d="M2.18406 21.3314C2.10224 21.6284 2.37273 21.9025 2.67078 21.8247L7.27812 20.6213C8.73247 21.409 10.3699 21.8275 12.037 21.8275H12.0419C17.5279 21.8275 21.9999 17.3815 21.9999 11.9163C21.9999 9.26735 20.9659 6.77594 19.0862 4.90491C17.2064 3.03397 14.7082 2 12.0419 2C6.55595 2 2.08399 6.44605 2.08399 11.9114C2.08336 13.65 2.54228 15.3582 3.41467 16.8645L2.18406 21.3314ZM4.86079 17.2629C4.96761 16.8752 4.91425 16.4608 4.71269 16.1127C3.97253 14.8348 3.58346 13.3855 3.58399 11.9114C3.58399 7.28158 7.37725 3.5 12.0419 3.5C14.3118 3.5 16.4294 4.37698 18.028 5.96805C19.6247 7.55737 20.4999 9.66611 20.4999 11.9163C20.4999 16.5459 16.7066 20.3275 12.0419 20.3275H12.037C10.6205 20.3275 9.22851 19.9718 7.99254 19.3023C7.65802 19.1211 7.26714 19.0738 6.89904 19.17L4.13664 19.8915L4.86079 17.2629Z" fill="currentColor"/>
                        </svg>
                        <span>Написать</span>
                    </a>
                    
                    <button @click="share(realEstate.id, realEstate.shortInfo.info, realEstate.price, realEstate.shortInfo.realtor.phone)" class="contact__button share__button" role="button">
                        <svg width="24" height="24" viewBox="0 0 24 24" fill="none" xmlns="http://www.w3.org/2000/svg" class="button__icon">
                            <path fill-rule="evenodd" clip-rule="evenodd" d="M14.25 5.5C14.25 3.70507 15.7051 2.25 17.5 2.25C19.2949 2.25 20.75 3.70507 20.75 5.5C20.75 7.29493 19.2949 8.75 17.5 8.75C16.5404 8.75 15.6779 8.33409 15.083 7.6727L12.3657 9.15487L9.32515 10.8923C9.59552 11.3664 9.75 11.9152 9.75 12.5C9.75 12.7963 9.71034 13.0834 9.63603 13.3562L15.083 16.3273C15.6779 15.6659 16.5404 15.25 17.5 15.25C19.2949 15.25 20.75 16.7051 20.75 18.5C20.75 20.2949 19.2949 21.75 17.5 21.75C15.7051 21.75 14.25 20.2949 14.25 18.5C14.25 18.2036 14.2897 17.9166 14.364 17.6438L8.91704 14.6727C8.32212 15.3341 7.45963 15.75 6.5 15.75C4.70507 15.75 3.25 14.2949 3.25 12.5C3.25 10.7051 4.70507 9.25 6.5 9.25C7.15068 9.25 7.7567 9.44122 8.26492 9.77052L11.6343 7.84514L14.364 6.35625C14.2897 6.08344 14.25 5.79635 14.25 5.5ZM17.5 3.75C16.5335 3.75 15.75 4.5335 15.75 5.5C15.75 6.4665 16.5335 7.25 17.5 7.25C18.4665 7.25 19.25 6.4665 19.25 5.5C19.25 4.5335 18.4665 3.75 17.5 3.75ZM6.5 10.75C5.5335 10.75 4.75 11.5335 4.75 12.5C4.75 13.4665 5.5335 14.25 6.5 14.25C7.4665 14.25 8.25 13.4665 8.25 12.5C8.25 11.5335 7.4665 10.75 6.5 10.75ZM15.75 18.5C15.75 17.5335 16.5335 16.75 17.5 16.75C18.4665 16.75 19.25 17.5335 19.25 18.5C19.25 19.4665 18.4665 20.25 17.5 20.25C16.5335 20.25 15.75 19.4665 15.75 18.5Z" fill="currentColor"/>
                        </svg>
                        <span>Поделиться</span>
                    </button>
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


/* Стили для кнопок контактов */
.item__content__share {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 12px;
  margin: 24px 0;
}

.contact__button {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  gap: 8px;
  padding: 16px 12px;
  border: 2px solid #e0e0e0;
  border-radius: 12px;
  background: #fff;
  color: #333;
  font-family: 'Calibri', sans-serif;
  font-size: 14px;
  font-weight: 600;
  text-decoration: none;
  cursor: pointer;
  transition: all 0.3s ease;
}

.contact__button .button__icon {
  width: 32px;
  height: 32px;
  transition: all 0.3s ease;
}

.contact__button span {
  text-align: center;
  line-height: 1.2;
}

/* Кнопка "Позвонить" */
.call__button {
  border-color: #0468ff;
  color: #0468ff;
}

.call__button:hover {
  background-color: #0468ff;
  color: #fff;
  transform: translateY(-2px);
  box-shadow: 0 4px 12px rgba(4, 104, 255, 0.3);
}

/* Кнопка "WhatsApp" */
.whatsapp__button {
  border-color: #25D366;
  color: #25D366;
}

.whatsapp__button:hover {
  background-color: #25D366;
  color: #fff;
  transform: translateY(-2px);
  box-shadow: 0 4px 12px rgba(37, 211, 102, 0.3);
}

/* Кнопка "Поделиться" */
.share__button {
  border-color: #ff9900;
  color: #ff9900;
}

.share__button:hover {
  background: linear-gradient(135deg, #ff9900 0%, #ff7426 100%);
  border-color: #ff9900;
  color: #fff;
  transform: translateY(-2px);
  box-shadow: 0 4px 12px rgba(255, 153, 0, 0.3);
}

/* Адаптивность для мобильных */
@media (max-width: 768px) {
  .item__content__share {
    grid-template-columns: 1fr;
    gap: 10px;
  }
  
  .contact__button {
    flex-direction: row;
    justify-content: flex-start;
    padding: 14px 16px;
  }
  
  .contact__button .button__icon {
    width: 24px;
    height: 24px;
  }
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


.button-80.redact_button:not(:disabled):hover {
  transform: scale(1.05);
  background-image: linear-gradient(92.83deg, #ff9900 0, #ff7426 100%);
  color: #f1f1f1;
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