import { createRouter, createWebHistory } from "vue-router";

import UserListView from '@/views/employee/head/UserListView.vue';
import HomeView from '../views/HomeView.vue';
import OfferView from '../views/OfferView.vue';
import RealEstateCreateUpdateView from '@/views/employee/realEstate/RealEstateCreateUpdateView.vue';
import SignInView from '../views/SignInView.vue';
import HistoryChanges from '@/views/employee/HistoryChanges.vue';
import MyOffersView from '../views/employee/realEstate/MyOffersView.vue';
import PageNotFoundView from '@/views/PageNotFoundView.vue';
import ApartmentComplexView from '@/views/employee/apartmentComplex/ApartmentComplexView.vue';
import PricePredictionView from '@/views/PricePredictionView.vue';

const routes = [
  {
    path: '/',
    name: "home",
    component: HomeView,
  },
  {
    path: '/users',
    name: 'users',
    component: UserListView
  },
  {
    path: '/real-estate/create',
    name: 'real-estate-create',
    component: RealEstateCreateUpdateView,
  },
  {
    path: '/real-estate/update/:id',
    name: 'real-estate-update',
    component: RealEstateCreateUpdateView
  },
  {
    path: '/offer/:id',
    name: "offer",
    component: OfferView,
  },
  {
    path: '/sign-in',
    name: "sign-in",
    component: SignInView
  },
  {
    path: '/history-changes',
    name: "history-changes",
    component: HistoryChanges
  },
  {
    path: '/my-offers',
    name: "my-offers",
    component: MyOffersView
  },
  {
    path: '/not-found',
    name: 'not-found',
    component: PageNotFoundView
  },
  {
    path: '/:pathMatch(.*)',
    redirect: '/not-found'
  },
  {
    path: '/apartment-complex',
    name: 'apartment-complex',
    component: ApartmentComplexView
  },
  {
    path: '/price-prediction',
    name: 'price-prediction',
    component: PricePredictionView
  }
];

const router = createRouter({
  history: createWebHistory(process.env.BASE_URL),
  routes
});

export default router;
