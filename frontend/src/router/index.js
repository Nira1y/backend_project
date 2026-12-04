import { createRouter, createWebHistory } from 'vue-router'
import HomeView from '../views/HomeView.vue'
import RecipeDetails from '../views/RecipeDetails.vue'
import LoginView from '../views/LoginView.vue'
import RegisterView from '../views/RegisterView.vue'

const router = createRouter({
  history: createWebHistory(),
  routes: [
    {
      path: '/',
      component: HomeView
    },
    {
      path: '/recipes/:id',
      component: RecipeDetails
    },
    {
    path: '/register',
    component: RegisterView
    },
    {
      path: '/login',
      component: LoginView
    }
  ]
})

export default router