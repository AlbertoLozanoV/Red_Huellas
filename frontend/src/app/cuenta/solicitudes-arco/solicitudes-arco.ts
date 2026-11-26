
import { Component, inject, ChangeDetectorRef } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { finalize } from 'rxjs';
import { Auth } from '../../services/auth';
import { DatePipe } from '@angular/common';
import {
  UsuarioService,
  SolicitudArco,
} from '../../services/usuario_service';

@Component({
  selector: 'app-solicitudes-arco',
  standalone: true,
imports: [FormsModule, DatePipe],
  templateUrl: './solicitudes-arco.html',
  styleUrl: './solicitudes-arco.css'
})
export class SolicitudesArco {

  private auth = inject(Auth);
  private usuarioService = inject(UsuarioService);
  private cdr = inject(ChangeDetectorRef);

  solicitudes: SolicitudArco[] = [];

  derecho: SolicitudArco['derecho'] = 'ACCESO';
  descripcion = '';

  cargando = false;
  enviando = false;
  eliminandoId: number | null = null;

  mensaje = '';
  tipoMensaje: 'exito' | 'error' = 'exito';

  ngOnInit(): void {
    this.cargarSolicitudes();
  }

  regresar(): void {
  window.history.back();
}

  cargarSolicitudes(): void {
    const usuario = this.auth.obtenerSesion();

    if (!usuario?.idUsuario) {
      this.mostrarMensaje(
        'No se pudo identificar tu sesión. Inicia sesión nuevamente.',
        'error'
      );
      return;
    }

    this.cargando = true;
    this.mensaje = '';

    this.usuarioService.obtenerSolicitudesArcoUsuario(usuario.idUsuario)
      .pipe(
        finalize(() => {
          this.cargando = false;
          this.cdr.detectChanges();
        })
      )
      .subscribe({
        next: (respuesta) => {
          this.solicitudes = respuesta;
        },
        error: (error) => {
          console.error('Error al cargar solicitudes ARCO:', error);
          this.mostrarMensaje(
            'No fue posible cargar tus solicitudes.',
            'error'
          );
        }
      });
  }

  crearSolicitud(): void {
    const usuario = this.auth.obtenerSesion();

    if (!usuario?.idUsuario) {
      this.mostrarMensaje('Tu sesión no es válida.', 'error');
      return;
    }

    if (!this.descripcion.trim()) {
      this.mostrarMensaje(
        'Escribe una descripción para tu solicitud.',
        'error'
      );
      return;
    }

    if (this.descripcion.trim().length > 1000) {
      this.mostrarMensaje(
        'La descripción no puede superar los 1000 caracteres.',
        'error'
      );
      return;
    }

    const nuevaSolicitud: SolicitudArco = {
      idUsuario: usuario.idUsuario,
      derecho: this.derecho,
      descripcion: this.descripcion.trim()
    };

    this.enviando = true;
    this.mensaje = '';

    this.usuarioService.crearSolicitudArco(nuevaSolicitud)
      .pipe(
        finalize(() => {
          this.enviando = false;
          this.cdr.detectChanges();
        })
      )
      .subscribe({
        next: () => {
          this.descripcion = '';
          this.derecho = 'ACCESO';

          this.mostrarMensaje(
            'Tu solicitud ARCO fue registrada correctamente.',
            'exito'
          );

          this.cargarSolicitudes();
        },
        error: (error) => {
          console.error('Error al crear solicitud ARCO:', error);

          this.mostrarMensaje(
            error.error?.message ||
            error.error?.mensaje ||
            'No fue posible registrar tu solicitud.',
            'error'
          );
        }
      });
  }

  eliminarSolicitud(id: number): void {
    const confirmar = window.confirm(
      '¿Estás seguro de que deseas eliminar esta solicitud?'
    );

    if (!confirmar) return;

    this.eliminandoId = id;

    this.usuarioService.eliminarSolicitudArco(id)
      .pipe(
        finalize(() => {
          this.eliminandoId = null;
          this.cdr.detectChanges();
        })
      )
      .subscribe({
        next: () => {
          this.solicitudes = this.solicitudes.filter(
            solicitud => solicitud.idSolicitudArco !== id
          );

          this.mostrarMensaje(
            'La solicitud fue eliminada correctamente.',
            'exito'
          );
        },
        error: (error) => {
          console.error('Error al eliminar solicitud ARCO:', error);

          this.mostrarMensaje(
            error.error?.message ||
            error.error?.mensaje ||
            'No fue posible eliminar la solicitud.',
            'error'
          );
        }
      });
  }

  obtenerNombreDerecho(derecho: string): string {
    const nombres: Record<string, string> = {
      ACCESO: 'Acceso',
      RECTIFICACION: 'Rectificación',
      CANCELACION: 'Cancelación',
      OPOSICION: 'Oposición'
    };

    return nombres[derecho] || derecho;
  }

  obtenerNombreEstado(estado: string): string {
    const nombres: Record<string, string> = {
      PENDIENTE: 'Pendiente',
      EN_REVISION: 'En revisión',
      ATENDIDA: 'Atendida',
      RECHAZADA: 'Rechazada'
    };

    return nombres[estado] || estado;
  }

  private mostrarMensaje(
    mensaje: string,
    tipo: 'exito' | 'error'
  ): void {
    this.mensaje = mensaje;
    this.tipoMensaje = tipo;
  }
}
