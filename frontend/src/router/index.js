import { createRouter, createWebHistory } from 'vue-router';
import StudentLogin from '../components/StudentLogin.vue';
import HelloWorld from '../components/HelloWorld.vue';
import FacultyView from '../components/FacultyView.vue'; // QUIZ 2

const routes = [
  {
    path: '/',
    name: 'Login',
    component: StudentLogin
  },
  {
    path: '/helloworld',
    name: 'HelloWorld',
    component: HelloWorld
  },
  // QUIZ 2: Faculty dashboard route
  {
    path: '/faculty',
    name: 'Faculty',
    component: FacultyView
  }
];

const router = createRouter({
  history: createWebHistory(),
  routes
});

export default router;