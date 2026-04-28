import { createRouter, createWebHistory, RouterView } from 'vue-router'

import PageNotFoundPage from '@/views/common/PageNotFoundPage.vue'
import LoginPage from '@/views/common/LoginPage.vue'
import PupilLayoutPage from '@/layouts/PupilLayoutPage.vue'
import MainMenuPage from '@/views/pupil/MainMenuPage.vue'
import ProfilePage from '@/views/pupil/ProfilePage.vue'
import MedalPage from '@/views/pupil/MedalPage.vue'
import InstructionPage from '@/views/pupil/InstructionPage.vue'
import HelpPage from '@/views/pupil/HelpPage.vue'
import NotebookPage from '@/views/pupil/NotebookPage.vue'
import MysteryOfTheWeekPage from '@/views/pupil/MysteryOfTheWeekPage.vue'
import LeaderboardPage from '@/views/pupil/LeaderboardPage.vue'
import GameMapPage from '@/views/pupil/GameMapPage.vue'
import MakeAvatarPage from '@/views/pupil/MakeAvatarPage.vue'
import DashboardPage from '@/views/teacher/DashboardPage.vue'
import PostOfficeView from "@/view/game/PostOfficeView.vue";
import NewsQuarterView from "@/view/game/NewsQuarterView.vue";
import PhotographerView from "@/view/game/PhotographerView.vue";
import GameMapView from "@/view/game/GameMapView.vue";
import DataCenterView from "@/view/game/DataCenterView.vue";

type SystemRole = 'PUPIL' | 'TEACHER'

const routes = [
  {
    path: '/',
    component: RouterView,
    children: [
      { path: '', redirect: { name: 'login' } },
      { path: 'login', name: 'login', component: LoginPage },
    ],
  },
  {
    path: '/pupil',
    component: PupilLayoutPage,
    meta: {
      allowedRoles: ['PUPIL', 'TEACHER'],
    },
    children: [
      { path: '', redirect: { name: 'menu' } },
      { path: 'menu', name: 'menu', component: MainMenuPage },
      { path: 'profile', name: 'profile', component: ProfilePage },
      { path: 'medal', name: 'medal', component: MedalPage },
      { path: 'instruction', name: 'instruction', component: InstructionPage },
      { path: 'help', name: 'help', component: HelpPage },
      { path: 'note', name: 'note', component: NotebookPage },
      { path: 'mystery', name: 'mystery', component: MysteryOfTheWeekPage },
      { path: 'leaderboard', name: 'leaderboard', component: LeaderboardPage },
      { path: 'game-map', name: 'gameMap', component: GameMapPage },
      { path: 'avatar', name: 'avatar', component: MakeAvatarPage },
      { path: 'temp-game-map', name: 'temp-game-map', component: GameMapView },
      { path: '/gamePostOffice', name: 'gamePostOffice', component: PostOfficeView,},
      { path: '/gameNewsQuarter', name: 'newsQuarter', component: NewsQuarterView,},
      { path: '/gamePhotographer', name: 'gamePhotographer', component: PhotographerView},
      { path: '/gameDataCenter', name: 'gameDataCenter', component: DataCenterView },
    ],
  },
  {
    path: '/teacher',
    component: RouterView,
    meta: {
      allowedRoles: ['TEACHER'],
    },
    children: [
      { path: '', redirect: { name: 'dashboard' } },
      { path: 'dashboard', name: 'dashboard', component: DashboardPage },
    ],
  },
  {
    path: '/:catchAll(.*)',
    name: 'NotFound',
    component: PageNotFoundPage,
  },
]

const router = createRouter({
  history: createWebHistory(import.meta.env.BASE_URL),
  routes,
})

// Enforce authentication for protected route groups.
router.beforeEach((to) => {
  const allowedRoles = to.meta.allowedRoles as SystemRole[] | undefined
  if (!allowedRoles || allowedRoles.length === 0) {
    return true
  }

  const loginToken = !!localStorage.getItem('token')
  if (!loginToken) {
    return { path: '/login' }
  }

  const role = localStorage.getItem('role') as SystemRole | null
  if (role && allowedRoles.includes(role)) {
    return true
  }

  if (role === 'TEACHER') {
    return { path: '/teacher/dashboard' }
  }

  return { path: '/pupil/menu' }
})

export default router
