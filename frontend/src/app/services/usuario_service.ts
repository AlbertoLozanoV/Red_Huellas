
import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';

export interface LoginResponse {
  idUsuario: number;
  idPersona: number;
  idRol: number;
  nombre: string;
  apellido: string;
  correo: string;
  mensaje: string;
}

export interface SolicitudArco {
  idSolicitudArco?: number;
  idUsuario: number;
  derecho: 'ACCESO' | 'RECTIFICACION' | 'CANCELACION' | 'OPOSICION';
  descripcion: string;
  estado?: string;
  fechaSolicitud?: string;
  respuesta?: string | null;
  fechaRespuesta?: string | null;
}

@Injectable({
  providedIn: 'root'
})
export class UsuarioService {

private apiUrl = 'https://reddehuellas-api.serveousercontent.com/api/usuarios';

private registroUrl = 'https://reddehuellas-api.serveousercontent.com/api/registro';

private loginUrl = 'https://reddehuellas-api.serveousercontent.com/api/login';

private solicitudesArcoUrl =
  'https://reddehuellas-api.serveousercontent.com/api/solicitudes-arco';

  private recuperacionPasswordUrl =
  'https://reddehuellas-api.serveousercontent.com/api/recuperacion-password';

  constructor(private http: HttpClient) {}

  obtenerUsuarios(): Observable<any> {
    return this.http.get(this.apiUrl);
  }

  registrarUsuario(usuario: {
    nombre: string;
    apellido: string;
    correo: string;
    password: string;
  }): Observable<any> {
    return this.http.post(this.registroUrl, usuario);
  }

  iniciarSesion(credenciales: {
    correo: string;
    password: string;
  }): Observable<LoginResponse> {
    return this.http.post<LoginResponse>(
      this.loginUrl,
      credenciales
    );
  }

  cambiarPassword(
  idUsuario: number,
  datos: CambiarPasswordRequest
): Observable<any> {

  return this.http.put(
    `${this.apiUrl}/${idUsuario}/cambiar-password`,
    datos
  );

}

  private solicitudesAdopcionUrl = 'https://reddehuellas-api.serveousercontent.com/api/solicitudes-adopcion';

crearSolicitudAdopcion(
  solicitud: SolicitudAdopcion
): Observable<any> {
  return this.http.post(this.solicitudesAdopcionUrl, solicitud);
}

// Crear una solicitud ARCO
crearSolicitudArco(solicitud: SolicitudArco): Observable<SolicitudArco> {
  return this.http.post<SolicitudArco>(
    this.solicitudesArcoUrl,
    solicitud
  );
}

// Consultar las solicitudes de un usuario
obtenerSolicitudesArcoUsuario(idUsuario: number): Observable<SolicitudArco[]> {
  return this.http.get<SolicitudArco[]>(
    `${this.solicitudesArcoUrl}/usuario/${idUsuario}`
  );
}

// Eliminar una solicitud pendiente
eliminarSolicitudArco(idSolicitud: number): Observable<void> {
  return this.http.delete<void>(
    `${this.solicitudesArcoUrl}/${idSolicitud}`
  );
}
solicitarRecuperacion(correo: string): Observable<{ mensaje: string }> {
  return this.http.post<{ mensaje: string }>(
    `${this.recuperacionPasswordUrl}/solicitar`,
    { correo }
  );
}


restablecerPassword(datos: {
  token: string;
  nuevaPassword: string;
}): Observable<{ mensaje: string }> {
  return this.http.post<{ mensaje: string }>(
    `${this.recuperacionPasswordUrl}/restablecer`,
    datos
  );
}

}

export interface SolicitudAdopcion {
  idUsuario: number;
  idAnimal: number;
  direccion: string;
  tieneAnimales: boolean;
  tipoAnimales: string;
  motivo: string;
  puedeCubrirGastos: boolean;
}

export interface CambiarPasswordRequest {
  passwordActual: string;
  passwordNueva: string;
}