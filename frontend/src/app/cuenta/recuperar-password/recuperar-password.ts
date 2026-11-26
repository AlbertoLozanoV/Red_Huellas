
import { Component, inject, ChangeDetectorRef } from '@angular/core';
import { RouterLink } from '@angular/router';
import { FormsModule } from '@angular/forms';
import { finalize } from 'rxjs';
import { UsuarioService } from '../../services/usuario_service';

@Component({
  imports: [RouterLink, FormsModule],
  selector: 'app-recuperar-password',
  styleUrl: './recuperar-password.css',
  templateUrl: './recuperar-password.html',
})
export class RecuperarPassword {

  private usuarioService = inject(UsuarioService);
  private cdr = inject(ChangeDetectorRef);

  correo: string = '';
  cargando: boolean = false;
  mensaje: string = '';
  error: string = '';

  solicitarRecuperacion(): void {

    this.mensaje = '';
    this.error = '';

    if (!this.correo.trim()) {
      this.error = 'Ingresa tu correo electrónico.';
      return;
    }

    const formatoEmail = /^[^\s@]+@[^\s@]+\.[^\s@]+$/;

    if (!formatoEmail.test(this.correo.trim())) {
      this.error = 'Ingresa un correo electrónico válido.';
      return;
    }

    this.cargando = true;

    this.usuarioService.solicitarRecuperacion(this.correo.trim())
      .pipe(
        finalize(() => {
          this.cargando = false;
          this.cdr.detectChanges();
        })
      )
      .subscribe({

        next: (respuesta) => {
          this.mensaje = respuesta.mensaje;
          this.cdr.detectChanges();
        },

        error: (error) => {
          console.error('Error al solicitar recuperación:', error);

          this.error = 'No fue posible procesar tu solicitud. Intenta nuevamente.';
          this.cdr.detectChanges();
        }

      });
  }
}
