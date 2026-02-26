import { Component, inject, OnInit, computed, signal, DestroyRef } from '@angular/core';
import { CommonModule } from '@angular/common';
import { ActivatedRoute, Router } from '@angular/router';
import { FormBuilder, FormGroup, Validators, ReactiveFormsModule } from '@angular/forms';
import { MatCardModule } from '@angular/material/card';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatInputModule } from '@angular/material/input';
import { MatButtonModule } from '@angular/material/button';
import { MatSlideToggleModule } from '@angular/material/slide-toggle';
import { MatIconModule } from '@angular/material/icon';
import { toSignal, takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { HttpErrorResponse } from '@angular/common/http';
import { BeneficioService } from '../../core/services/beneficio.service';
import { ErrorHandlerService } from '../../core/services/error-handler.service';
import { Beneficio } from '../../shared/models/beneficio.model';
@Component({
  selector: 'app-beneficio-form',
  standalone: true,
  imports: [
    CommonModule,
    ReactiveFormsModule,
    MatCardModule,
    MatFormFieldModule,
    MatInputModule,
    MatButtonModule,
    MatSlideToggleModule,
    MatIconModule
  ],
  templateUrl: './beneficio-form.component.html',
  styleUrls: ['./beneficio-form.component.scss']
})
export class BeneficioFormComponent implements OnInit {
  private readonly fb = inject(FormBuilder);
  private readonly beneficioService = inject(BeneficioService);
  private readonly errorHandler = inject(ErrorHandlerService);
  private readonly router = inject(Router);
  private readonly route = inject(ActivatedRoute);
  private readonly destroyRef = inject(DestroyRef);
  private readonly params = toSignal(this.route.params);
  readonly isEditMode = computed(() => !!this.params()?.['id']);
  readonly beneficioId = computed(() => this.params()?.['id'] ? +this.params()!['id'] : undefined);
  readonly loading = signal(false);
  beneficioForm: FormGroup;
  constructor() {
    this.beneficioForm = this.fb.group({
      nome: ['', [Validators.required, Validators.minLength(3)]],
      valor: [0, [Validators.required, Validators.min(0.01)]],
      ativo: [true]
    });
  }
  ngOnInit(): void {
    const id = this.beneficioId();
    if (id) {
      this.carregarBeneficio(id);
    }
  }
  private carregarBeneficio(id: number): void {
    this.loading.set(true);
    this.beneficioService.buscarPorId(id)
      .pipe(takeUntilDestroyed(this.destroyRef))
      .subscribe({
        next: (beneficio: Beneficio) => {
          this.beneficioForm.patchValue({
            nome: beneficio.nome,
            valor: beneficio.valor,
            ativo: beneficio.ativo
          });
          this.loading.set(false);
        },
        error: (error: HttpErrorResponse) => {
          this.errorHandler.handleError(error);
          this.loading.set(false);
          this.voltar();
        }
      });
  }
  salvar(): void {
    if (this.beneficioForm.invalid) {
      this.errorHandler.showError('Por favor, preencha todos os campos obrigatórios corretamente.');
      this.marcarCamposComoTouched();
      return;
    }
    const beneficio: Beneficio = this.beneficioForm.value;
    const id = this.beneficioId();
    this.loading.set(true);
    const operation$ = id
      ? this.beneficioService.atualizar(id, beneficio)
      : this.beneficioService.criar(beneficio);
    const successMessage = id
      ? 'Benefício atualizado com sucesso!'
      : 'Benefício criado com sucesso!';
    operation$.pipe(takeUntilDestroyed(this.destroyRef)).subscribe({
      next: () => {
        this.errorHandler.showSuccess(successMessage);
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
    Object.keys(this.beneficioForm.controls).forEach(key => {
      this.beneficioForm.get(key)?.markAsTouched();
    });
  }
  voltar(): void {
    this.router.navigate(['/beneficios']);
  }
  getErrorMessage(fieldName: string): string {
    const field = this.beneficioForm.get(fieldName);
    if (field?.hasError('required')) {
      return 'Este campo é obrigatório';
    }
    if (field?.hasError('minlength')) {
      const minLength = field.getError('minlength').requiredLength;
      return `Mínimo de ${minLength} caracteres`;
    }
    if (field?.hasError('min')) {
      return 'O valor deve ser maior que zero';
    }
    return '';
  }
}
