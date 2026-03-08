/**
 * Interface que representa um Benefício retornado pela API.
 */
export interface Beneficio {
  id: number;
  nome: string;
  descricao: string | null;
  valor: number;
  ativo: boolean;
}

/**
 * Interface para criação ou atualização de um Benefício.
 */
export interface BeneficioRequest {
  nome: string;
  descricao: string | null;
  valor: number;
  ativo: boolean;
}

/**
 * Interface para a operação de transferência entre Benefícios.
 */
export interface TransferenciaRequest {
  fromId: number;
  toId: number;
  amount: number;
}

/**
 * Interface para resposta de erro padronizada da API.
 */
export interface ApiError {
  timestamp: string;
  status: number;
  error: string;
  message: string;
  fieldErrors?: FieldError[];
}

/**
 * Interface para detalhe de erro em um campo específico.
 */
export interface FieldError {
  field: string;
  message: string;
}
