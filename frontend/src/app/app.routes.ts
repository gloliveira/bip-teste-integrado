import { Routes } from '@angular/router';
import { BeneficioListComponent } from './components/beneficio-list/beneficio-list.component';
import { BeneficioFormComponent } from './components/beneficio-form/beneficio-form.component';
import { TransferenciaFormComponent } from './components/transferencia-form/transferencia-form.component';

/**
 * Definição das rotas da aplicação Angular.
 */
export const routes: Routes = [
  { path: '', redirectTo: '/beneficios', pathMatch: 'full' },
  { path: 'beneficios', component: BeneficioListComponent },
  { path: 'beneficios/novo', component: BeneficioFormComponent },
  { path: 'beneficios/:id/editar', component: BeneficioFormComponent },
  { path: 'transferencia', component: TransferenciaFormComponent },
  { path: '**', redirectTo: '/beneficios' }
];
