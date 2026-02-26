import { Routes } from '@angular/router';
import { BeneficioListComponent } from './features/beneficio-list/beneficio-list.component';
import { BeneficioFormComponent } from './features/beneficio-form/beneficio-form.component';
import { TransferenciaComponent } from './features/transferencia/transferencia.component';
import { DashboardComponent } from './features/dashboard/dashboard.component';
export const routes: Routes = [
  { path: '', redirectTo: '/dashboard', pathMatch: 'full' },
  { path: 'dashboard', component: DashboardComponent },
  { path: 'beneficios', component: BeneficioListComponent },
  { path: 'beneficios/novo', component: BeneficioFormComponent },
  { path: 'beneficios/editar/:id', component: BeneficioFormComponent },
  { path: 'transferencia', component: TransferenciaComponent },
  { path: '**', redirectTo: '/dashboard' }
];
