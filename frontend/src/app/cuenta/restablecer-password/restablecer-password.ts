
import { Component, inject, ChangeDetectorRef } from '@angular/core';
import { ActivatedRoute, Router, RouterLink } from '@angular/router';
import { FormsModule } from '@angular/forms';
import { finalize } from 'rxjs';
import { UsuarioService } from '../../services/usuario_service';

@Component({
  imports: [FormsModule, RouterLink],
  selector: 'app-restablecer-password',
  styleUrl: './restablecer-password.css',
  templateUrl: './restablecer-password.html',
})
export class RestablecerPassword {

  private route = inject(ActivatedRoute);
  private router = inject(Router);
  private usuarioService = inject(UsuarioService);
  private cdr = inject(ChangeDetectorRef);

  token: string = '';

  nuevaPassword: string = '';
  confirmarPassword: string = '';

  mostrarPassword: boolean = false;
  mostrarConfirmacion: boolean = false;

  cargando: boolean = false;
  mensaje: string = '';
  error: string = '';
  exito: boolean = false;

  constructor() {
    this.token = this.route.snapshot.queryParamMap.get('token') || '';

    if (!this.token) {
      this.error = 'El enlace de recuperación no es válido o está incompleto.';
    }
  }

  restablecerPassword(): void {

    this.mensaje = '';
    this.error = '';
    this.exito = false;

    if (!this.token) {
      this.error = 'No se encontró un token de recuperación válido.';
      return;
    }

    if (!this.nuevaPassword || !this.confirmarPassword) {
      this.error = 'Debes llenar ambos campos.';
      return;
    }

    if (this.nuevaPassword.length < 8) {
      this.error = 'La contraseña debe tener al menos 8 caracteres.';
      return;
    }

    if (this.nuevaPassword !== this.confirmarPassword) {
      this.error = 'Las contraseñas no coinciden.';
      return;
    }

    this.cargando = true;

    this.usuarioService.restablecerPassword({
      token: this.token,
      nuevaPassword: this.nuevaPassword
    })
    .pipe(
      finalize(() => {
        this.cargando = false;
        this.cdr.detectChanges();
      })
    )
    .subscribe({

      next: (respuesta) => {
        this.mensaje = respuesta.mensaje;
        this.exito = true;
        this.nuevaPassword = '';
        this.confirmarPassword = '';
        this.cdr.detectChanges();
      },

      error: (error) => {
        console.error('Error al restablecer contraseña:', error);

        this.error = error.error?.mensaje ||
          'No fue posible restablecer la contraseña. El enlace podría haber expirado o ya haberse utilizado.';

        this.cdr.detectChanges();
      }

    });
  }

  irLogin(): void {
    this.router.navigate(['/formulario-login']);
  }
}
