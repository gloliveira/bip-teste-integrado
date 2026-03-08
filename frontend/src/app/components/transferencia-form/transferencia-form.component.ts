import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { RouterModule, Router } from '@angular/router';
import { ReactiveFormsModule, FormBuilder, FormGroup, Validators } from '@angular/forms';
import { BeneficioService } from '../../services/beneficio.service';
import { Beneficio, ApiError } from '../../models/beneficio.model';

/**
 * Componente para realização de transferências entre Benefícios.
 *
 * Carrega a lista de benefícios ativos para seleção de origem e destino,
 * e exibe feedback visual do resultado da operação.
 */
@Component({
  selector: 'app-transferencia-form',
  standalone: true,
  imports: [CommonModule, RouterModule, ReactiveFormsModule],
  templateUrl: './transferencia-form.component.html',
  styleUrls: ['./transferencia-form.component.css']
})
export class TransferenciaFormComponent implements OnInit {

  form!: FormGroup;
  beneficios: Beneficio[] = [];
  carregando = false;
  transferindo = false;
  mensagemSucesso = '';
  mensagemErro = '';
  errosCampos: { [key: string]: string } = {};

  constructor(
    private fb: FormBuilder,
    private beneficioService: BeneficioService,
    private router: Router
  ) {}

  ngOnInit(): void {
    this.inicializarFormulario();
    this.carregarBeneficios();
  }

  private inicializarFormulario(): void {
    this.form = this.fb.group({
      fromId: [null, [Validators.required]],
      toId: [null, [Validators.required]],
      amount: [null, [
        Validators.required,
        Validators.min(0.01)
      ]]
    }, { validators: this.validarIdsDistintos });
  }

  private validarIdsDistintos(group: FormGroup): { [key: string]: boolean } | null {
    const fromId = group.get('fromId')?.value;
    const toId = group.get('toId')?.value;
    if (fromId && toId && fromId === toId) {
      return { idsIguais: true };
    }
    return null;
  }

  private carregarBeneficios(): void {
    this.carregando = true;
    this.beneficioService.listar().subscribe({
      next: (data) => {
        this.beneficios = data;
        this.carregando = false;
      },
      error: () => {
        this.mensagemErro = 'Erro ao carregar benefícios.';
        this.carregando = false;
      }
    });
  }

  transferir(): void {
    if (this.form.invalid) {
      this.form.markAllAsTouched();
      return;
    }

    this.transferindo = true;
    this.mensagemErro = '';
    this.mensagemSucesso = '';
    this.errosCampos = {};

    this.beneficioService.transferir(this.form.value).subscribe({
      next: () => {
        this.transferindo = false;
        this.mensagemSucesso = 'Transferência realizada com sucesso!';
        this.form.reset();
        setTimeout(() => this.router.navigate(['/beneficios']), 2000);
      },
      error: (err) => {
        this.transferindo = false;
        const apiError: ApiError = err.error;

        if (apiError?.fieldErrors && apiError.fieldErrors.length > 0) {
          apiError.fieldErrors.forEach(fe => {
            this.errosCampos[fe.field] = fe.message;
          });
          this.mensagemErro = 'Corrija os erros abaixo e tente novamente.';
        } else {
          this.mensagemErro = apiError?.message || 'Erro ao realizar transferência.';
        }
      }
    });
  }

  campoInvalido(campo: string): boolean {
    const control = this.form.get(campo);
    return !!(control && control.invalid && (control.dirty || control.touched));
  }

  get fromIdControl() { return this.form.get('fromId')!; }
  get toIdControl() { return this.form.get('toId')!; }
  get amountControl() { return this.form.get('amount')!; }

  getBeneficioNome(id: number): string {
    const b = this.beneficios.find(b => b.id === id);
    return b ? `${b.nome} (Saldo: ${this.formatarValor(b.valor)})` : '';
  }

  formatarValor(valor: number): string {
    return new Intl.NumberFormat('pt-BR', {
      style: 'currency',
      currency: 'BRL'
    }).format(valor);
  }
}
