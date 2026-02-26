import { Component, inject, effect, signal, computed, DestroyRef } from '@angular/core';
import { CommonModule } from '@angular/common';
import { Router, ActivatedRoute } from '@angular/router';
import { FormBuilder, FormGroup, Validators, ReactiveFormsModule } from '@angular/forms';
import { MatCardModule } from '@angular/material/card';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatSelectModule } from '@angular/material/select';
import { MatInputModule } from '@angular/material/input';
import { MatButtonModule } from '@angular/material/button';
import { MatIconModule } from '@angular/material/icon';
import { MatDialog } from '@angular/material/dialog';
import { toSignal, takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { HttpErrorResponse } from '@angular/common/http';
import { BeneficioService } from '../../core/services/beneficio.service';
import { ErrorHandlerService } from '../../core/services/error-handler.service';
import { Beneficio } from '../../shared/models/beneficio.model';
import { Transferencia } from '../../shared/models/transferencia.model';
import { ConfirmDialogComponent } from '../../shared/components/confirm-dialog/confirm-dialog.component';
@Component({
  selector: 'app-transferencia',
  standalone: true,
  imports: [
    CommonModule,
    ReactiveFormsModule,
    MatCardModule,
    MatFormFieldModule,
    MatSelectModule,
    MatInputModule,
    MatButtonModule,
    MatIconModule
  ],
  templateUrl: './transferencia.component.html',
  styleUrls: ['./transferencia.component.scss']
})
export class TransferenciaComponent {
  private readonly fb = inject(FormBuilder);
  private readonly beneficioService = inject(BeneficioService);
  private readonly errorHandler = inject(ErrorHandlerService);
  private readonly router = inject(Router);
  private readonly route = inject(ActivatedRoute);
  private readonly dialog = inject(MatDialog);
  private readonly destroyRef = inject(DestroyRef);
  private readonly queryParams = toSignal(this.route.queryParams);
  readonly beneficios = signal<Beneficio[]>([]);
  readonly fromIdSignal = signal<number | null>(null);
  readonly toIdSignal = signal<number | null>(null);
  readonly beneficiosOrigem = computed(() => this.beneficios());
  readonly beneficiosDestino = computed(() => {
    const fromId = this.fromIdSignal();
    return this.beneficios().filter((b: Beneficio) => b.id !== fromId);
  });
  readonly beneficioOrigem = computed(() => {
    const fromId = this.fromIdSignal();
    return this.beneficios().find((b: Beneficio) => b.id === fromId);
  });
  readonly beneficioDestino = computed(() => {
    const toId = this.toIdSignal();
    return this.beneficios().find((b: Beneficio) => b.id === toId);
  });
  readonly loading = signal(false);
  transferenciaForm: FormGroup;
  constructor() {
    this.transferenciaForm = this.fb.group({
      fromId: [null, Validators.required],
      toId: [null, Validators.required],
      amount: [0, [Validators.required, Validators.min(0.01)]]
    });
    this.transferenciaForm.get('fromId')?.valueChanges
      .pipe(takeUntilDestroyed(this.destroyRef))
      .subscribe((value: any) => this.fromIdSignal.set(value ? +value : null));
    this.transferenciaForm.get('toId')?.valueChanges
      .pipe(takeUntilDestroyed(this.destroyRef))
      .subscribe((value: any) => this.toIdSignal.set(value ? +value : null));
    this.carregarBeneficios();
    effect(() => {
      const params = this.queryParams();
      if (params?.['fromId']) {
        const fromId = +params['fromId'];
        this.transferenciaForm.patchValue({ fromId });
        this.fromIdSignal.set(fromId);
      }
    });
  }
  private carregarBeneficios(): void {
    this.loading.set(true);
    this.beneficioService.listarTodos(true)
      .pipe(takeUntilDestroyed(this.destroyRef))
      .subscribe({
        next: (data: Beneficio[]) => {
          this.beneficios.set(data);
          this.loading.set(false);
        },
        error: (error: HttpErrorResponse) => {
          this.errorHandler.handleError(error);
          this.loading.set(false);
        }
      });
  }
  onOrigemChange(): void {
    const fromId = this.transferenciaForm.get('fromId')?.value;
    const toId = this.transferenciaForm.get('toId')?.value;
    if (toId && +toId === +fromId) {
      this.transferenciaForm.patchValue({ toId: null });
      this.toIdSignal.set(null);
    }
  }
  onDestinoChange(): void {
  }
  calcularSaldoFinal(beneficio: Beneficio | undefined, isOrigem: boolean = false): number {
    if (!beneficio) return 0;
    const amount = this.transferenciaForm.get('amount')?.value || 0;
    if (isOrigem) {
      return beneficio.valor - amount;
    } else {
      return beneficio.valor + amount;
    }
  }
  transferir(): void {
    if (this.transferenciaForm.invalid) {
      this.errorHandler.showError('Por favor, preencha todos os campos corretamente.');
      this.marcarCamposComoTouched();
      return;
    }
    const transferencia: Transferencia = this.transferenciaForm.value;
    const origem = this.beneficioOrigem();
    const destino = this.beneficioDestino();
    if (origem && transferencia.amount > origem.valor) {
      this.errorHandler.showError('Saldo insuficiente para realizar a transferência');
      return;
    }
    const dialogRef = this.dialog.open(ConfirmDialogComponent, {
      width: '450px',
      data: {
        title: 'Confirmar Transferência',
        message: `Transferir ${this.formatarValor(transferencia.amount)} de "${origem?.nome}" para "${destino?.nome}"?`,
        confirmText: 'Confirmar',
        cancelText: 'Cancelar'
      }
    });
    dialogRef.afterClosed().subscribe((result: boolean | undefined) => {
      if (result) {
        this.executarTransferencia(transferencia);
      }
    });
  }
  private executarTransferencia(transferencia: Transferencia): void {
    this.loading.set(true);
    this.beneficioService.transferir(transferencia)
      .pipe(takeUntilDestroyed(this.destroyRef))
      .subscribe({
        next: () => {
          this.errorHandler.showSuccess('Transferência realizada com sucesso!');
          this.loading.set(false);
          this.voltar();
        },
        error: (error: HttpErrorResponse) => {
          this.errorHandler.handleError(error);
          this.loading.set(false);
        }
      });
  }
  marcarCamposComoTouched(): void {
    Object.keys(this.transferenciaForm.controls).forEach(key => {
      this.transferenciaForm.get(key)?.markAsTouched();
    });
  }
  voltar(): void {
    this.router.navigate(['/beneficios']);
  }
  formatarValor(valor: number): string {
    return new Intl.NumberFormat('pt-BR', {
      style: 'currency',
      currency: 'BRL'
    }).format(valor);
  }
  getErrorMessage(fieldName: string): string {
    const field = this.transferenciaForm.get(fieldName);
    if (field?.hasError('required')) {
      return 'Este campo é obrigatório';
    }
    if (field?.hasError('min')) {
      return 'O valor deve ser maior que zero';
    }
    return '';
  }
}
