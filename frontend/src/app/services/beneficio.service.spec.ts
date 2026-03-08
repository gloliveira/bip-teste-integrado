import { TestBed } from '@angular/core/testing';
import { HttpClientTestingModule, HttpTestingController } from '@angular/common/http/testing';
import { BeneficioService } from './beneficio.service';
import { Beneficio, BeneficioRequest, TransferenciaRequest } from '../models/beneficio.model';
import { environment } from '../../environments/environment';

describe('BeneficioService', () => {
  let service: BeneficioService;
  let httpMock: HttpTestingController;
  const apiUrl = `${environment.apiUrl}/beneficios`;

  const mockBeneficioA: Beneficio = {
    id: 1,
    nome: 'Beneficio A',
    descricao: 'Descrição A',
    valor: 1000.00,
    ativo: true
  };

  const mockBeneficioB: Beneficio = {
    id: 2,
    nome: 'Beneficio B',
    descricao: 'Descrição B',
    valor: 500.00,
    ativo: true
  };

  beforeEach(() => {
    TestBed.configureTestingModule({
      imports: [HttpClientTestingModule],
      providers: [BeneficioService]
    });
    service = TestBed.inject(BeneficioService);
    httpMock = TestBed.inject(HttpTestingController);
  });

  afterEach(() => {
    httpMock.verify();
  });

  it('deve ser criado', () => {
    expect(service).toBeTruthy();
  });

  describe('listar', () => {
    it('deve retornar lista de benefícios via GET', () => {
      service.listar().subscribe(beneficios => {
        expect(beneficios.length).toBe(2);
        expect(beneficios[0].nome).toBe('Beneficio A');
      });

      const req = httpMock.expectOne(apiUrl);
      expect(req.request.method).toBe('GET');
      req.flush([mockBeneficioA, mockBeneficioB]);
    });

    it('deve filtrar por ativo=true quando parâmetro informado', () => {
      service.listar(true).subscribe();

      const req = httpMock.expectOne(`${apiUrl}?ativo=true`);
      expect(req.request.method).toBe('GET');
      req.flush([mockBeneficioA]);
    });
  });

  describe('buscarPorId', () => {
    it('deve retornar benefício pelo ID via GET', () => {
      service.buscarPorId(1).subscribe(beneficio => {
        expect(beneficio.id).toBe(1);
        expect(beneficio.nome).toBe('Beneficio A');
      });

      const req = httpMock.expectOne(`${apiUrl}/1`);
      expect(req.request.method).toBe('GET');
      req.flush(mockBeneficioA);
    });
  });

  describe('criar', () => {
    it('deve criar benefício via POST e retornar o criado', () => {
      const request: BeneficioRequest = {
        nome: 'Novo Beneficio',
        descricao: 'Nova Desc',
        valor: 300.00,
        ativo: true
      };

      service.criar(request).subscribe(beneficio => {
        expect(beneficio.id).toBe(3);
        expect(beneficio.nome).toBe('Novo Beneficio');
      });

      const req = httpMock.expectOne(apiUrl);
      expect(req.request.method).toBe('POST');
      expect(req.request.body).toEqual(request);
      req.flush({ id: 3, ...request });
    });
  });

  describe('atualizar', () => {
    it('deve atualizar benefício via PUT', () => {
      const request: BeneficioRequest = {
        nome: 'Atualizado',
        descricao: 'Nova Desc',
        valor: 999.00,
        ativo: false
      };

      service.atualizar(1, request).subscribe(beneficio => {
        expect(beneficio.nome).toBe('Atualizado');
      });

      const req = httpMock.expectOne(`${apiUrl}/1`);
      expect(req.request.method).toBe('PUT');
      req.flush({ id: 1, ...request });
    });
  });

  describe('deletar', () => {
    it('deve deletar benefício via DELETE', () => {
      service.deletar(1).subscribe();

      const req = httpMock.expectOne(`${apiUrl}/1`);
      expect(req.request.method).toBe('DELETE');
      req.flush(null);
    });
  });

  describe('transferir', () => {
    it('deve realizar transferência via POST', () => {
      const request: TransferenciaRequest = {
        fromId: 1,
        toId: 2,
        amount: 300.00
      };

      service.transferir(request).subscribe();

      const req = httpMock.expectOne(`${apiUrl}/transferencia`);
      expect(req.request.method).toBe('POST');
      expect(req.request.body).toEqual(request);
      req.flush(null);
    });
  });
});
