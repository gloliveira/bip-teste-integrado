import { Injectable } from '@angular/core';
import { HttpClient, HttpParams } from '@angular/common/http';
import { Observable } from 'rxjs';
import { Beneficio, BeneficioRequest, TransferenciaRequest } from '../models/beneficio.model';
import { environment } from '../../environments/environment';

/**
 * Serviço Angular responsável por toda a comunicação com a API REST de Benefícios.
 *
 * Encapsula as chamadas HTTP, mantendo os componentes desacoplados
 * dos detalhes de comunicação com o backend.
 */
@Injectable({
  providedIn: 'root'
})
export class BeneficioService {

  private readonly apiUrl = `${environment.apiUrl}/beneficios`;

  constructor(private http: HttpClient) {}

  /**
   * Lista todos os benefícios, com filtro opcional por status ativo.
   */
  listar(ativo?: boolean): Observable<Beneficio[]> {
    let params = new HttpParams();
    if (ativo !== undefined && ativo !== null) {
      params = params.set('ativo', ativo.toString());
    }
    return this.http.get<Beneficio[]>(this.apiUrl, { params });
  }

  /**
   * Busca um benefício pelo ID.
   */
  buscarPorId(id: number): Observable<Beneficio> {
    return this.http.get<Beneficio>(`${this.apiUrl}/${id}`);
  }

  /**
   * Cria um novo benefício.
   */
  criar(request: BeneficioRequest): Observable<Beneficio> {
    return this.http.post<Beneficio>(this.apiUrl, request);
  }

  /**
   * Atualiza um benefício existente.
   */
  atualizar(id: number, request: BeneficioRequest): Observable<Beneficio> {
    return this.http.put<Beneficio>(`${this.apiUrl}/${id}`, request);
  }

  /**
   * Remove um benefício pelo ID.
   */
  deletar(id: number): Observable<void> {
    return this.http.delete<void>(`${this.apiUrl}/${id}`);
  }

  /**
   * Realiza transferência de valor entre dois benefícios.
   */
  transferir(request: TransferenciaRequest): Observable<void> {
    return this.http.post<void>(`${this.apiUrl}/transferencia`, request);
  }
}
