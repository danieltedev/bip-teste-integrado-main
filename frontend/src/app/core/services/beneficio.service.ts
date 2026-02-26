import { Injectable } from '@angular/core';
import { HttpClient, HttpParams } from '@angular/common/http';
import { Observable } from 'rxjs';
import { environment } from '../../../environments/environment';
import { Beneficio } from '../../shared/models/beneficio.model';
import { Transferencia } from '../../shared/models/transferencia.model';
import { Estatisticas } from '../../shared/models/estatisticas.model';
@Injectable({
  providedIn: 'root'
})
export class BeneficioService {
  private apiUrl = `${environment.apiUrl}/beneficios`;
  constructor(private http: HttpClient) {}
  listarTodos(apenasAtivos = false): Observable<Beneficio[]> {
    let params = new HttpParams();
    if (apenasAtivos) {
      params = params.set('apenasAtivos', 'true');
    }
    return this.http.get<Beneficio[]>(this.apiUrl, { params });
  }
  buscarPorId(id: number): Observable<Beneficio> {
    return this.http.get<Beneficio>(`${this.apiUrl}/${id}`);
  }
  buscarPorNome(nome: string): Observable<Beneficio[]> {
    const params = new HttpParams().set('nome', nome);
    return this.http.get<Beneficio[]>(`${this.apiUrl}/buscar`, { params });
  }
  criar(beneficio: Beneficio): Observable<Beneficio> {
    return this.http.post<Beneficio>(this.apiUrl, beneficio);
  }
  atualizar(id: number, beneficio: Beneficio): Observable<Beneficio> {
    return this.http.put<Beneficio>(`${this.apiUrl}/${id}`, beneficio);
  }
  desativar(id: number): Observable<void> {
    return this.http.patch<void>(`${this.apiUrl}/${id}/desativar`, {});
  }
  deletar(id: number): Observable<void> {
    return this.http.delete<void>(`${this.apiUrl}/${id}`);
  }
  transferir(transferencia: Transferencia): Observable<void> {
    return this.http.post<void>(`${this.apiUrl}/transferir`, transferencia);
  }
  obterEstatisticas(): Observable<Estatisticas> {
    return this.http.get<Estatisticas>(`${this.apiUrl}/estatisticas`);
  }
}
