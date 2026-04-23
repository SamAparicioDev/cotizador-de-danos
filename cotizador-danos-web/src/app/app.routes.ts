import { Routes } from '@angular/router';
import { authGuard } from './core/guards/auth.guard';
import { roleGuard } from './core/guards/role.guard';

export const routes: Routes = [
  { path: '', redirectTo: 'cotizador', pathMatch: 'full' },
  {
    path: 'login',
    loadComponent: () =>
      import('./ui/auth/pages/login.page').then(m => m.LoginPage),
  },
  {
    path: 'forbidden',
    loadComponent: () =>
      import('./ui/auth/pages/forbidden.page').then(m => m.ForbiddenPage),
  },
  {
    path: 'cotizador',
    canActivate: [authGuard],
    loadComponent: () =>
      import('./ui/cotizador/pages/cotizador.page').then(m => m.CotizadorPage),
  },
  {
    path: 'quotes/:folio/general-info',
    canActivate: [authGuard],
    loadComponent: () =>
      import('./ui/general-info/pages/general-info.page').then(m => m.GeneralInfoPage),
  },
  // Rutas de admin y secciones pendientes redirigen al dashboard principal
  { path: 'admin', redirectTo: 'cotizador', pathMatch: 'full' },
  { path: 'polizas', redirectTo: 'cotizador', pathMatch: 'full' },
  { path: 'asegurados', redirectTo: 'cotizador', pathMatch: 'full' },
  // Cualquier ruta desconocida → login (el authGuard de cotizador se encarga del resto)
  { path: '**', redirectTo: 'login' },
];
