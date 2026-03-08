import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { RouterModule, ActivatedRoute, Router } from '@angular/router';
import { ReactiveFormsModule, FormBuilder, FormGroup, Validators } from '@angular/forms';
import { BeneficioService } from '../../services/beneficio.service';
import { ApiError } from '../../models/beneficio.model';

/**
 * Componente de formulário para criação e edição de Benefícios.
 *
 * Utiliza Reactive Forms com validações client-side e exibe
 * erros de validação server-side retornados pela API.
 */
@Component({
  selector: 'app-beneficio-form',
  standalone: true,
  imports: [CommonModule, RouterModule, ReactiveFormsModule],
  templateUrl: './beneficio-form.component.html',
  styleUrls: ['./beneficio-form.component.css']
})
export class BeneficioFormComponent implements OnInit {

  form!: FormGroup;
  modoEdicao = false;
  beneficioId?: number;
  carregando = false;
  salvando = false;
  mensagemErro = '';
  errosCampos: { [key: string]: string } = {};

  constructor(
    private fb: FormBuilder,
    private beneficioService: BeneficioService,
    private route: ActivatedRoute,
    private router: Router
  ) {}

  ngOnInit(): void {
    this.inicializarFormulario();

    const id = this.route.snapshot.paramMap.get('id');
    if (id) {
      this.modoEdicao = true;
      this.beneficioId = Number(id);
      this.carregarBeneficio(this.beneficioId);
    }
  }

  private inicializarFormulario(): void {
    this.form = this.fb.group({
      nome: ['', [
        Validators.required,
        Validators.minLength(2),
        Validators.maxLength(100)
      ]],
      descricao: ['', [Validators.maxLength(255)]],
      valor: [null, [
        Validators.required,
        Validators.min(0)
      ]],
      ativo: [true, [Validators.required]]
    });
  }

  private carregarBeneficio(id: number): void {
    this.carregando = true;
    this.beneficioService.buscarPorId(id).subscribe({
      next: (beneficio) => {
        this.form.patchValue({
          nome: beneficio.nome,
          descricao: beneficio.descricao,
          valor: beneficio.valor,
          ativo: beneficio.ativo
        });
        this.carregando = false;
      },
      error: (err) => {
        this.mensagemErro = err?.error?.message || 'Erro ao carregar benefício.';
        this.carregando = false;
      }
    });
  }

  salvar(): void {
    if (this.form.invalid) {
      this.form.markAllAsTouched();
      return;
    }

    this.salvando = true;
    this.mensagemErro = '';
    this.errosCampos = {};

    const request = this.form.value;

    const operacao = this.modoEdicao
        ? this.beneficioService.atualizar(this.beneficioId!, request)
        : this.beneficioService.criar(request);

    operacao.subscribe({
      next: () => {
        this.salvando = false;
        this.router.navigate(['/beneficios']);
      },
      error: (err) => {
        this.salvando = false;
        const apiError: ApiError = err.error;

        if (apiError?.fieldErrors && apiError.fieldErrors.length > 0) {
          apiError.fieldErrors.forEach(fe => {
            this.errosCampos[fe.field] = fe.message;
          });
          this.mensagemErro = 'Corrija os erros abaixo e tente novamente.';
        } else {
          this.mensagemErro = apiError?.message || 'Erro ao salvar benefício.';
        }
      }
    });
  }

  // Helpers para acesso aos controles no template
  get nomeControl() { return this.form.get('nome')!; }
  get descricaoControl() { return this.form.get('descricao')!; }
  get valorControl() { return this.form.get('valor')!; }
  get ativoControl() { return this.form.get('ativo')!; }

  campoInvalido(campo: string): boolean {
    const control = this.form.get(campo);
    return !!(control && control.invalid && (control.dirty || control.touched));
  }

  erroServidor(campo: string): string | null {
    return this.errosCampos[campo] || null;
  }
}
