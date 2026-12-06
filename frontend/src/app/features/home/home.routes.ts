import { Routes } from '@angular/router';

export const HOME_ROUTES: Routes = [
  {
    path: 'grupos',
    loadComponent: () => import('./pages/groups-page/groups-page').then((m) => m.GroupsPage),
  },
  {
    path: 'administradores',
    loadComponent: () => import('./pages/administrators-page/administrators-page').then((m) => m.AdministratorsPage),
  },
  {
    path: 'unidades',
    loadComponent: () => import('./pages/unit-admin-page/unit-admin-page').then((m) => m.UnitAdminPage),
  },
  {
    path: 'activos',
    loadComponent: () => import('./pages/asset-fixed-page/asset-fixed-page').then((m) => m.AssetFixedPage),
  },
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

