import { createRouter, createWebHistory } from 'vue-router'

import PageNotFoundView from '@/view/common/PageNotFoundView.vue'
import LoginPage from '@/view/common/LoginPage.vue'
import MainMenuMapView from '@/view/pupil/MainMenuView.vue'
import ProfileView from '@/view/pupil/ProfileView.vue'
import MedalView from '@/view/pupil/MedalView.vue'
import InstructionView from '@/view/pupil/InstructionView.vue'
import HelpPageView from '@/view/pupil/HelpPageView.vue'
import NoteBookView from '@/view/pupil/NotebookView.vue'
import MysteryOfTheWeekView from '@/view/pupil/MysteryOfTheWeekView.vue'
import LeaderboardView from '@/view/pupil/LeaderboardView.vue'
import GameMapView from '@/view/pupil/GameMapView.vue'
import MakeAvatarView from '@/view/pupil/MakeAvatarView.vue'
import PostOfficeView from '@/view/game/PostOfficeView.vue'
import NewsQuarterView from "@/view/game/NewsQuarterView.vue";
import PhotographerView from '@/view/game/PhotographerView.vue';

const routes = [
  {
    path: '/',
    component: LoginPage,
    meta: {
      requiresAuth: true,
    }
  },
  {
    path: '/:catchAll(.*)',
    name: 'NotFound',
    component: PageNotFoundView,
  },
  {
    path: '/login',
    name: 'login',
    component: LoginPage,
    meta: {
      requiresAuth: false,
    }
  },
  {
    path: '/pupilMenu',
    name: 'pupilMenu',
    component: MainMenuMapView,
  },
  {
    path: '/pupilProfile',
    name: 'pupilProfile',
    component: ProfileView,
  },
  {
    path: '/pupilMedal',
    name: 'pupilMedal',
    component: MedalView,
  },
  {
    path: '/pupilInstruction',
    name: 'pupilInstruction',
    component: InstructionView,
  },
  {
    path: '/pupilHelp',
    name: 'pupilHelp',
    component: HelpPageView,
  },
  {
    path: '/pupilNote',
    name: 'pupilNote',
    component: NoteBookView,
  },
  {
    path: '/pupilMystery',
    name: 'pupilMystery',
    component: MysteryOfTheWeekView,
  },
  {
    path: '/pupilLeaderboard',
    name: 'pupilLeaderboard',
    component: LeaderboardView,
  },
  {
    path: '/pupilGameMap',
    name: 'pupilGameMap',
    component: GameMapView,
  },
  {
    path: '/pupilAvatar',
    name: 'pupilAvatar',
    component: MakeAvatarView,
  },
  {
  path: '/gamePostOffice',
  name: 'gamePostOffice',
  component: PostOfficeView,
  },
  {  path: '/gameNewsQuarter',
    name: 'newsQuarter',
    component: NewsQuarterView,
  },
  {
  path: '/gamePhotographer',
  name: 'gamePhotographer',
  component: PhotographerView
  },
]

const router = createRouter({
  history: createWebHistory(import.meta.env.BASE_URL),
  routes,
})

/** Auth */
router.beforeEach((to) => {
  const loginToken = !!localStorage.getItem('token')
  if(to.meta.requiresAuth && !loginToken) {
    return { path: '/login'}
  }

  return true
})

export default router
