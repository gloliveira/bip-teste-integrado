import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { RouterModule } from '@angular/router';
import { FormsModule } from '@angular/forms';
import { Beneficio } from '../../models/beneficio.model';
import { BeneficioService } from '../../services/beneficio.service';

/**
 * Componente responsável pela listagem de benefícios com filtro por status.
 * Permite navegar para criação, edição e exclusão de benefícios.
 */
@Component({
  selector: 'app-beneficio-list',
  standalone: true,
  imports: [CommonModule, RouterModule, FormsModule],
  templateUrl: './beneficio-list.component.html',
  styleUrls: ['./beneficio-list.component.css']
})
export class BeneficioListComponent implements OnInit {

  beneficios: Beneficio[] = [];
  filtroAtivo: string = '';
  carregando = false;
  mensagemSucesso = '';
  mensagemErro = '';

  constructor(private beneficioService: BeneficioService) {}

  ngOnInit(): void {
    this.carregarBeneficios();
  }

  carregarBeneficios(): void {
    this.carregando = true;
    this.mensagemErro = '';

    const filtro = this.filtroAtivo === '' ? undefined
        : this.filtroAtivo === 'true';

    this.beneficioService.listar(filtro).subscribe({
      next: (data) => {
        this.beneficios = data;
        this.carregando = false;
      },
      error: (err) => {
        this.mensagemErro = 'Erro ao carregar benefícios. Tente novamente.';
        this.carregando = false;
        console.error(err);
      }
    });
  }

  deletar(id: number, nome: string): void {
    if (!confirm(`Deseja realmente excluir o benefício "${nome}"?`)) {
      return;
    }

    this.beneficioService.deletar(id).subscribe({
      next: () => {
        this.mensagemSucesso = `Benefício "${nome}" excluído com sucesso.`;
        this.mensagemErro = '';
        this.carregarBeneficios();
        setTimeout(() => this.mensagemSucesso = '', 3000);
      },
      error: (err) => {
        this.mensagemErro = err?.error?.message || 'Erro ao excluir benefício.';
        this.mensagemSucesso = '';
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
