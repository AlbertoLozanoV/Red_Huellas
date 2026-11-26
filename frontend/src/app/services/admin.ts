import { Injectable } from '@angular/core';
import { HttpClient, HttpParams } from '@angular/common/http';

@Injectable({
  providedIn: 'root'
})
export class AdminService {

  private apiUrl = 'https://reddehuellas-api.serveousercontent.com/api';

  constructor(private http: HttpClient) {}

  obtenerEstadisticas() {
  return this.http.get<{
    totalAnimales: number;
    totalUsuarios: number;
    totalAdopciones: number;
    totalReportes: number;
  }>(`${this.apiUrl}/admin/estadisticas`);
}

  obtenerReportes() {
    return this.http.get<any[]>(`${this.apiUrl}/reportes`);
  }

  obtenerUsuarios() {
    return this.http.get<any[]>(`${this.apiUrl}/usuarios`);
  }

  obtenerAnimales() {
    return this.http.get<any[]>(`${this.apiUrl}/animales`);
  }

  obtenerSolicitudesAdopcion() {
    return this.http.get<any[]>(`${this.apiUrl}/solicitudes-adopcion`);
  }

  obtenerEspecies() {
  return this.http.get<any[]>(`${this.apiUrl}/especies`);
}

obtenerRazasPorEspecie(idEspecie: number) {
  return this.http.get<any[]>(
    `${this.apiUrl}/razas/especie/${idEspecie}`
  );
}

crearAnimal(animal: any) {
  return this.http.post<any>(`${this.apiUrl}/animales`, animal);
}

actualizarAnimal(id: number, animal: any) {
  return this.http.put<any>(`${this.apiUrl}/animales/${id}`, animal);
}

eliminarAnimal(id: number) {
  return this.http.delete<void>(`${this.apiUrl}/animales/${id}`);
}

actualizarSolicitudAdopcion(id: number, solicitud: any) {
  return this.http.put<any>(
    `${this.apiUrl}/solicitudes-adopcion/${id}`,
    solicitud
  );
}

eliminarSolicitudAdopcion(id: number) {
  return this.http.delete<void>(
    `${this.apiUrl}/solicitudes-adopcion/${id}`
  );
}

obtenerPersonas() {
  return this.http.get<any[]>(`${this.apiUrl}/personas`);
}



obtenerReportesAdmin(
  pagina: number = 0,
  tamano: number = 20,
  estado: string = 'TODOS',
  condicion: string = 'TODAS',
  busqueda: string = ''
) {
  let params = new HttpParams()
    .set('page', pagina)
    .set('size', tamano);

  if (estado !== 'TODOS') {
    params = params.set('estado', estado);
  }

  if (condicion !== 'TODAS') {
    params = params.set('condicion', condicion);
  }

  if (busqueda.trim()) {
    params = params.set('busqueda', busqueda.trim());
  }

  return this.http.get<{
    content: any[];
    totalElements: number;
    totalPages: number;
    number: number;
    size: number;
    first: boolean;
    last: boolean;
  }>(`${this.apiUrl}/admin/reportes`, { params });
}



actualizarEstadoReporte(id: number, estado: string) {
  return this.http.put<any>(
    `${this.apiUrl}/admin/reportes/${id}/estado`,
    { estado }
  );
}


obtenerSolicitudesArcoAdmin(
  pagina: number = 0,
  tamano: number = 20,
  estado: string = 'TODOS',
  derecho: string = 'TODOS',
  busqueda: string = ''
) {
  let params = new HttpParams()
    .set('page', pagina)
    .set('size', tamano);

  if (estado !== 'TODOS') {
    params = params.set('estado', estado);
  }

  if (derecho !== 'TODOS') {
    params = params.set('derecho', derecho);
  }

  if (busqueda.trim()) {
    params = params.set('busqueda', busqueda.trim());
  }

  return this.http.get<{
    content: any[];
    totalElements: number;
    totalPages: number;
    number: number;
    size: number;
    first: boolean;
    last: boolean;
  }>(`${this.apiUrl}/solicitudes-arco/admin`, { params });
}


responderSolicitudArco(id: number, estado: string, respuesta: string) {
  return this.http.put<any>(
    `${this.apiUrl}/solicitudes-arco/admin/${id}/responder`,
    {
      estado,
      respuesta
    }
  );
}

obtenerAnimalesAdmin(
  pagina: number = 0,
  tamano: number = 20,
  especie: string = '',
  condicion: string = '',
  busqueda: string = ''
) {
  let params = new HttpParams()
    .set('page', pagina)
    .set('size', tamano);

  if (especie) {
    params = params.set('especie', especie);
  }

  if (condicion) {
    params = params.set('condicion', condicion);
  }

  if (busqueda.trim()) {
    params = params.set('busqueda', busqueda.trim());
  }

  return this.http.get<{
    content: any[];
    totalElements: number;
    totalPages: number;
    number: number;
    size: number;
    first: boolean;
    last: boolean;
  }>(`${this.apiUrl}/animales/admin`, { params });
}


obtenerSolicitudesAdopcionAdmin(
  pagina = 0,
  tamano = 20,
  estado = 'TODAS',
  busqueda = ''
) {
  let params = new HttpParams()
    .set('page', pagina)
    .set('size', tamano);

  if (estado !== 'TODAS') {
    params = params.set('estado', estado);
  }

  if (busqueda.trim()) {
    params = params.set('busqueda', busqueda.trim());
  }

  return this.http.get<{
    content: any[];
    totalElements: number;
    totalPages: number;
    number: number;
    size: number;
    first: boolean;
    last: boolean;
  }>(`${this.apiUrl}/solicitudes-adopcion/admin`, { params });
}

}