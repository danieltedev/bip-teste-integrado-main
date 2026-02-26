import { Component, inject, DestroyRef } from '@angular/core';
import { CommonModule } from '@angular/common';
import { Router } from '@angular/router';
import { MatTableModule } from '@angular/material/table';
import { MatButtonModule } from '@angular/material/button';
import { MatIconModule } from '@angular/material/icon';
import { MatCardModule } from '@angular/material/card';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatInputModule } from '@angular/material/input';
import { MatSlideToggleModule } from '@angular/material/slide-toggle';
import { MatTooltipModule } from '@angular/material/tooltip';
import { MatDialog, MatDialogModule } from '@angular/material/dialog';
import { FormsModule } from '@angular/forms';
import { Observable, BehaviorSubject, switchMap, catchError, of, startWith } from 'rxjs';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { HttpErrorResponse } from '@angular/common/http';
import { BeneficioService } from '../../core/services/beneficio.service';
import { ErrorHandlerService } from '../../core/services/error-handler.service';
import { Beneficio } from '../../shared/models/beneficio.model';
import { ConfirmDialogComponent } from '../../shared/components/confirm-dialog/confirm-dialog.component';
@Component({
  selector: 'app-beneficio-list',
  standalone: true,
  imports: [
    CommonModule,
    FormsModule,
    MatTableModule,
    MatButtonModule,
    MatIconModule,
    MatCardModule,
    MatFormFieldModule,
    MatInputModule,
    MatSlideToggleModule,
    MatTooltipModule,
    MatDialogModule
  ],
  templateUrl: './beneficio-list.component.html',
  styleUrls: ['./beneficio-list.component.scss']
})
export class BeneficioListComponent {
  private readonly beneficioService = inject(BeneficioService);
  private readonly errorHandler = inject(ErrorHandlerService);
  private readonly router = inject(Router);
  private readonly dialog = inject(MatDialog);
  private readonly destroyRef = inject(DestroyRef);
  displayedColumns: string[] = ['id', 'nome', 'valor', 'ativo', 'actions'];
  searchTerm = '';
  apenasAtivos = false;
  private refresh$ = new BehaviorSubject<void>(undefined);
  beneficios$: Observable<Beneficio[]> = this.refresh$.pipe(
    switchMap(() => {
      if (this.searchTerm.trim()) {
        return this.beneficioService.buscarPorNome(this.searchTerm);
      }
      return this.beneficioService.listarTodos(this.apenasAtivos);
    }),
    catchError((error: HttpErrorResponse) => {
      this.errorHandler.handleError(error);
      return of([]);
    }),
    startWith([])
  );
  buscarPorNome(): void {
    this.refresh$.next();
  }
  toggleAtivos(): void {
    this.refresh$.next();
  }
  private recarregar(): void {
    this.refresh$.next();
  }
  criar(): void {
    this.router.navigate(['/beneficios/novo']);
  }
  editar(id: number): void {
    this.router.navigate(['/beneficios/editar', id]);
  }
  transferir(beneficio: Beneficio): void {
    this.router.navigate(['/transferencia'], { 
      queryParams: { fromId: beneficio.id } 
    });
  }
  desativar(beneficio: Beneficio): void {
    const dialogRef = this.dialog.open(ConfirmDialogComponent, {
      width: '400px',
      data: {
        title: 'Desativar Benefício',
        message: `Deseja realmente desativar o benefício "${beneficio.nome}"?`,
        confirmText: 'Desativar',
        cancelText: 'Cancelar'
      }
    });
    dialogRef.afterClosed()
      .pipe(takeUntilDestroyed(this.destroyRef))
      .subscribe((result: boolean | undefined) => {
        if (result && beneficio.id) {
          this.beneficioService.desativar(beneficio.id)
            .pipe(takeUntilDestroyed(this.destroyRef))
            .subscribe({
              next: () => {
                this.errorHandler.showSuccess('Benefício desativado com sucesso!');
                this.recarregar();
              },
              error: (error: HttpErrorResponse) => {
                this.errorHandler.handleError(error);
              }
            });
        }
      });
  }
  deletar(beneficio: Beneficio): void {
    const dialogRef = this.dialog.open(ConfirmDialogComponent, {
      width: '400px',
      data: {
        title: 'Deletar Benefício',
        message: `Deseja realmente deletar o benefício "${beneficio.nome}"? Esta ação não pode ser desfeita.`,
        confirmText: 'Deletar',
        cancelText: 'Cancelar'
      }
    });
    dialogRef.afterClosed()
      .pipe(takeUntilDestroyed(this.destroyRef))
      .subscribe((result: boolean | undefined) => {
        if (result && beneficio.id) {
          this.beneficioService.deletar(beneficio.id)
            .pipe(takeUntilDestroyed(this.destroyRef))
            .subscribe({
              next: () => {
                this.errorHandler.showSuccess('Benefício deletado com sucesso!');
                this.recarregar();
              },
              error: (error: HttpErrorResponse) => {
                this.errorHandler.handleError(error);
              }
            });
        }
      });
  }
  formatarValor(valor: number): string {
    return new Intl.NumberFormat('pt-BR', {
      style: 'currency',
      currency: 'BRL'
    }).format(valor);
  }
}
