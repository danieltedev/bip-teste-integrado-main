import { Component, inject } from '@angular/core';
import { CommonModule } from '@angular/common';
import { MatCardModule } from '@angular/material/card';
import { MatIconModule } from '@angular/material/icon';
import { HttpErrorResponse } from '@angular/common/http';
import { catchError, of } from 'rxjs';
import { BeneficioService } from '../../core/services/beneficio.service';
import { ErrorHandlerService } from '../../core/services/error-handler.service';
@Component({
  selector: 'app-dashboard',
  standalone: true,
  imports: [CommonModule, MatCardModule, MatIconModule],
  templateUrl: './dashboard.component.html',
  styleUrls: ['./dashboard.component.scss']
})
export class DashboardComponent {
  private readonly beneficioService = inject(BeneficioService);
  private readonly errorHandler = inject(ErrorHandlerService);
  estatisticas$ = this.beneficioService.obterEstatisticas().pipe(
    catchError((error: HttpErrorResponse) => {
      this.errorHandler.handleError(error);
      return of(null);
    })
  );
  formatarValor(valor: number): string {
    return new Intl.NumberFormat('pt-BR', {
      style: 'currency',
      currency: 'BRL'
    }).format(valor);
  }
}
