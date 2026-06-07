import { createRouter, createWebHistory } from 'vue-router'
import { useUserStore } from '../stores/user'
import Login from '../views/Login.vue'
import Register from '../views/Register.vue'
import Layout from '../views/Layout.vue'
import AnimalList from '../views/AnimalList.vue'
import AnimalDetail from '../views/AnimalDetail.vue'
import Recognize from '../views/Recognize.vue'
import MyApplications from '../views/MyApplications.vue'
import AdminReview from '../views/AdminReview.vue'
import CatHouseList from '../views/CatHouseList.vue'

const routes = [
  { path: '/login', component: Login },
  { path: '/register', component: Register },
  {
    path: '/',
    component: Layout,
    meta: { requiresAuth: true },
    children: [
      { path: '', redirect: '/animals' },
      { path: 'animals', component: AnimalList },
      { path: 'animals/:id', component: AnimalDetail },
      { path: 'houses', component: CatHouseList },
      { path: 'recognize', component: Recognize, meta: { userOnly: true } },
      { path: 'applications', component: MyApplications, meta: { userOnly: true } },
      { path: 'admin/reviews', component: AdminReview, meta: { requiresAdmin: true } }
    ]
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

router.beforeEach((to) => {
  const user = useUserStore()
  if (to.meta.requiresAuth && !user.isLoggedIn) {
    return '/login'
  }
  if ((to.path === '/login' || to.path === '/register') && user.isLoggedIn) {
    return '/animals'
  }
  if (to.meta.requiresAdmin && !user.isAdmin) {
    return '/animals'
  }
  if (to.meta.userOnly && user.isAdmin) {
    return '/animals'
  }
  return true
})

export default router
