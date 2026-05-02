import { createRouter, createWebHistory, RouterView } from 'vue-router'

import PageNotFoundPage from '@/views/common/PageNotFoundPage.vue'
import LoginPage from '@/views/common/LoginPage.vue'
import PupilLayoutPage from '@/layouts/PupilLayoutPage.vue'
import TeacherLayoutPage from '@/layouts/TeacherLayoutPage.vue'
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
import ClassroomDashboardPage from '@/views/teacher/ClassroomDashboardPage.vue'
import ManageClassroomPage from '@/views/teacher/ManageClassroomPage.vue'

import PostOfficeView from '@/views/game/PostOfficeView.vue'
import NewsQuarterView from '@/views/game/NewsQuarterView.vue'
import PhotographerView from '@/views/game/PhotographerView.vue'
import DataCenterView from '@/views/game/DataCenterView.vue'

import { useAuthStore } from '@/stores/auth'
import { SystemRole } from '@/types/systemRole'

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
      allowedRoles: [SystemRole.PUPIL, SystemRole.TEACHER],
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
      { path: '/gamePostOffice', name: 'gamePostOffice', component: PostOfficeView },
      { path: '/gameNewsQuarter', name: 'newsQuarter', component: NewsQuarterView },
      { path: '/gamePhotographer', name: 'gamePhotographer', component: PhotographerView },
      { path: '/gameDataCenter', name: 'gameDataCenter', component: DataCenterView },
    ],
  },
  {
    path: '/teacher',
    component: TeacherLayoutPage,
    meta: {
      allowedRoles: [SystemRole.TEACHER],
    },
    children: [
      {
        path: '',
        redirect: { name: 'dashboard' },
      },
      {
        path: 'dashboard',
        name: 'dashboard',
        component: ClassroomDashboardPage,
      },
      {
        path: 'classroom/:classroomId',
        name: 'manageClassroom',
        component: ManageClassroomPage,
      },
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
router.beforeEach(async (to) => {
  const allowedRoles = to.meta.allowedRoles as SystemRole[] | undefined
  if (!allowedRoles || allowedRoles.length === 0) {
    return true
  }

  const authStore = useAuthStore()

  // Wait for the initial silent refresh to complete before evaluating auth state,
  // so a page reload doesn't incorrectly redirect an authenticated user to /login.
  await authStore.waitForInit()

  if (!authStore.isAuthenticated) {
    return { path: '/login' }
  }

  const role = authStore.role as SystemRole | null
  if (role && allowedRoles.includes(role)) {
    return true
  }

  if (role === SystemRole.TEACHER) {
    return { path: '/teacher/dashboard' }
  }

  return { path: '/pupil/menu' }
})

export default router
