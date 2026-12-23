import { Routes } from '@angular/router';
import { rolGuard } from './core/rol-guard';
import { Libros } from './paginas/libros/libros';
import { LibroForm } from './paginas/libro-form/libro-form';
import { Login } from './paginas/login/login';
import { ReportePrestamos } from './paginas/reporte-prestamos/reporte-prestamos';

export const routes: Routes = [
  { path: '', redirectTo: 'libros', pathMatch: 'full' },
  { path: 'libros', component: Libros },
  { path: 'libros/nuevo', component: LibroForm, canActivate: [rolGuard] },
  { path: 'libros/:id/editar', component: LibroForm, canActivate: [rolGuard] },
  { path: 'reportes/prestamos', component: ReportePrestamos, canActivate: [rolGuard] },
  { path: 'login', component: Login },
  { path: '**', redirectTo: 'libros' },
];
