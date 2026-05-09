<template>
  <div class="wrapper">
    <div class="height-fixer">
      <header class="header">
        <div class="header__container">
          <div class="burger__background" v-show="burger_clicked" @click.self="burger_clicked = !burger_clicked"></div>

          <div class="header__burger" @click="burger_clicked = !burger_clicked">
            <div class="header__burger__line_1" :class="burger_clicked ? 'active':''"></div>
            <div class="header__burger__line_2" :class="burger_clicked ? 'active':''"></div>
            <div class="header__burger__line_3" :class="burger_clicked ? 'active':''"></div>
          </div>

          <div style="width: 30px;"></div>

          <div class="header__body" :class="burger_clicked ? 'active':''">
            <ul class="header__list">
              <li>
                <router-link to="/" class="menu__link" >
                  Главная
                  <div :class="$router.currentRoute.value.path == '/'?'menu__link__active':'menu__link__underline'"></div>
                </router-link>
              </li>
              <li>
                <router-link to="/price-prediction" class="menu__link" >
                  Прогноз цен
                  <div :class="$router.currentRoute.value.path == '/price-prediction'?'menu__link__active':'menu__link__underline'"></div>
                </router-link>
              </li>
              <li v-if="this.$store.getters.getRole && this.$store.getters.getRole !== 'ADMIN'">
                <router-link to="/my-offers" class="menu__link" >
                  Мои недвижимости
                  <div :class="$router.currentRoute.value.path == '/my-offers'?'menu__link__active':'menu__link__underline'"></div>
                </router-link>
              </li>
              <li style="overflow: visible;" v-if="this.$store.getters.getToken">
                <a class="menu__dropdown" @click="dropdown_clicked = !dropdown_clicked">
                  <span>Команды</span>
                  <svg width="18" height="18" viewBox="0 0 24 24" fill="none" xmlns="http://www.w3.org/2000/svg">
                    <path d="M19.9201 8.95001L13.4001 15.47C12.6301 16.24 11.3701 16.24 10.6001 15.47L4.08008 8.95001" stroke="#292D32" stroke-width="1.5" stroke-miterlimit="10" stroke-linecap="round" stroke-linejoin="round"/>
                  </svg>
                  <div class="menu__dropdown__body" v-show="dropdown_clicked">
                    <router-link to="/users" class="menu__dropdown__item" v-if="this.$store.getters.getRole === 'ADMIN' || this.$store.getters.getRole === 'HEAD'">
                      Сотрудники
                    </router-link>
                    <router-link to="/history-changes" class="menu__dropdown__item" v-if="this.$store.getters.getRole === 'ADMIN' || this.$store.getters.getRole === 'HEAD'">
                      История
                    </router-link>
                  </div>
                </a>
              </li>
            </ul>

          </div>
        </div>
      </header>

      <div class="m-top"></div>

      <router-view/>
    </div>
  </div>
</template>

<script>
import '@/assets/css/button_style.css';
import '@/assets/css/client_style.css';
import '@/assets/css/double_button_style.css';
import '@/assets/css/file_upload_style.css';
import '@/assets/css/filter_style.css';
import '@/assets/css/input_style.css';
import '@/assets/css/label_style.css';
import '@/assets/css/multi-select-style.css';
import '@/assets/css/select_style.css';
import "@/assets/css/style.css";
import '@/assets/css/table_style.css';


export default {
  name: 'App',
  components: {
    
  },
  data() {
    return {
      burger_clicked: false,
      dropdown_clicked: false
    }
  },
  methods: {
  }
}
</script>

<style lang="scss">

  /* Set the theme color of the component */
  $themeColor: #F5D103;
  $bgColor: #adadad;

  /* import theme style */
  @import '~vue-slider-component/lib/theme/default.scss';

  .custom-tooltip {
    transform: translateY(5px);
  }
  .custom-tooltip.focus {
    font-weight: bold;
    font-family: 'Poppins', sans-serif;
  }

  .custom-dot {
    width: 100%;
    height: 100%;
    border-radius: 0;
    background-color: #ff9900;
    transition: all .3s;
  }
  .custom-dot:hover {
    transform: rotateZ(45deg);
  }
  .custom-dot.focus {
    border-radius: 50%;
  }

</style>