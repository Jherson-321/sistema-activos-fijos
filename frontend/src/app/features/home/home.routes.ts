import { Routes } from '@angular/router';

export const HOME_ROUTES: Routes = [
  {
    path: 'inicio',
    loadComponent: () => import('./pages/menu-page/menu-page').then((m) => m.MenuPage),
  },
  {
    path: '',
    pathMatch: 'full',
    loadComponent: () => import('./pages/home-page/home-page').then((m) => m.HomePage),
  },
];
