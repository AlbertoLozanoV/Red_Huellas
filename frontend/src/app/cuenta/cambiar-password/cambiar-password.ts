
import { Component, inject } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { Router } from '@angular/router';
import { Auth } from '../../services/auth';
import { UsuarioService } from '../../services/usuario_service';
import { ChangeDetectorRef } from '@angular/core';
import { finalize } from 'rxjs';

@Component({
  selector: 'app-cambiar-password',
  standalone: true,
  imports: [FormsModule],
  styleUrl: './cambiar-password.css',
  templateUrl: './cambiar-password.html',
})
export class CambiarPassword {

  private auth = inject(Auth);
  private usuarioService = inject(UsuarioService);
  private router = inject(Router);

  private cdr = inject(ChangeDetectorRef);

  passwordActual = '';
  passwordNueva = '';
  confirmarPassword = '';

  mostrarActual = false;
  mostrarNueva = false;
  mostrarConfirmacion = false;

  cargando = false;
  mensaje = '';
  tipoMensaje: 'exito' | 'error' = 'error';


cambiarPassword(): void {

  this.mensaje = '';

  const usuario = this.auth.obtenerSesion();

  if (!usuario || !usuario.idUsuario) {
    this.mostrarMensaje(
      'No se encontró una sesión válida. Inicia sesión nuevamente.',
      'error'
    );
    return;
  }

  if (!this.passwordActual || !this.passwordNueva || !this.confirmarPassword) {
    this.mostrarMensaje('Debes completar todos los campos.', 'error');
    return;
  }

  if (this.passwordNueva.length < 8) {
    this.mostrarMensaje(
      'La nueva contraseña debe tener al menos 8 caracteres.',
      'error'
    );
    return;
  }

  if (this.passwordNueva !== this.confirmarPassword) {
    this.mostrarMensaje(
      'Las contraseñas nuevas no coinciden.',
      'error'
    );
    return;
  }

  if (this.passwordActual === this.passwordNueva) {
    this.mostrarMensaje(
      'La nueva contraseña debe ser diferente a la actual.',
      'error'
    );
    return;
  }

  this.cargando = true;
  this.cdr.detectChanges();

  this.usuarioService.cambiarPassword(usuario.idUsuario, {
    passwordActual: this.passwordActual,
    passwordNueva: this.passwordNueva
  })
  .pipe(
    finalize(() => {
      this.cargando = false;
      this.cdr.detectChanges();
    })
  )
  .subscribe({

    next: (respuesta) => {

      console.log('Respuesta del cambio de contraseña:', respuesta);

      this.mostrarMensaje(
        respuesta?.mensaje || 'Contraseña actualizada correctamente.',
        'exito'
      );

      this.passwordActual = '';
      this.passwordNueva = '';
      this.confirmarPassword = '';

      this.mostrarActual = false;
      this.mostrarNueva = false;
      this.mostrarConfirmacion = false;

      this.cdr.detectChanges();

    },

    error: (error) => {

      console.error('Error al cambiar contraseña:', error);

      const mensajeError =
        error.error?.detail ||
        error.error?.message ||
        error.error?.mensaje ||
        'No se pudo actualizar la contraseña. Intenta nuevamente.';

      this.mostrarMensaje(mensajeError, 'error');

      this.cdr.detectChanges();

    }

  });

}

  private mostrarMensaje(
    mensaje: string,
    tipo: 'exito' | 'error'
  ): void {

    this.mensaje = mensaje;
    this.tipoMensaje = tipo;

  }

  regresar(): void {
    this.router.navigate(['/']);
  }

}
