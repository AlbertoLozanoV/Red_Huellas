
import { Component, inject } from '@angular/core';
import { Router, RouterLink } from '@angular/router';
import { loginInterfaz } from '../../models/loginInterfaz';
import { Auth } from '../../services/auth';
import { UsuarioService } from '../../services/usuario_service';

@Component({
  imports: [RouterLink],
  selector: 'app-login-form',
  styleUrl: './login-form.css',
  templateUrl: './login-form.html',
})
export class LoginForm {

  private router = inject(Router);
  private auth = inject(Auth);
  private usuarioService = inject(UsuarioService);

  cargando: boolean = false;

  onSubmit(
    event: Event,
    txtEmail: string,
    txtPass: string
  ): void {

    event.preventDefault();
    event.stopPropagation();

    if (!txtEmail.trim() || !txtPass.trim()) {
      alert('Por favor, llena todos los campos antes de iniciar sesión.');
      return;
    }

    const formatoEmail = /^[^\s@]+@[^\s@]+\.[^\s@]+$/;

    if (!formatoEmail.test(txtEmail.trim())) {
      alert(
        'Por favor, ingresa un correo electrónico válido (ejemplo@correo.com).'
      );
      return;
    }

    const credenciales: loginInterfaz = {
      email: txtEmail.trim(),
      pass: txtPass
    };

    this.cargando = true;

    this.usuarioService.iniciarSesion({
      correo: credenciales.email,
      password: credenciales.pass
    }).subscribe({

      next: (respuesta) => {

        console.log('Inicio de sesión correcto:', respuesta);

        this.auth.establecerSesion(respuesta);

        this.cargando = false;

        // Redirección según el rol
        if (Number(respuesta.idRol) === 2) {
          this.router.navigate(['/admin']);
        } else {
          this.router.navigate(['/']);
        }

      },

      error: (error) => {

        console.error('Error al iniciar sesión:', error);

        this.cargando = false;

        if (error.status === 401) {
          alert('Correo o contraseña incorrectos.');
        }
        else if (error.status === 0) {
          alert('No se pudo conectar con el servidor.');
        }
        else {
          alert('Ocurrió un error al iniciar sesión. Intenta nuevamente.');
        }

      }

    });
  }
}
