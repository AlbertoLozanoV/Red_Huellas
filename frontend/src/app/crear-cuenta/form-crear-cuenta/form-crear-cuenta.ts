
import { Component } from '@angular/core';
import { Router, RouterLink } from '@angular/router';
import { crearCuentaInterfaz } from '../../models/crearCuentaInterfaz';
import { UsuarioService } from '../../services/usuario_service';

@Component({
  selector: 'app-form-crear-cuenta',
  standalone: true,
  imports: [RouterLink],
  templateUrl: './form-crear-cuenta.html',
  styleUrl: './form-crear-cuenta.css'
})
export class FormCrearCuenta {

  cargando: boolean = false;

  usuario: crearCuentaInterfaz = {
    nombre: '',
    apellido: '',
    correo: '',
    contraseña: '',
    contraseñaConfirm: ''
  };

  constructor(
    private router: Router,
    private usuarioService: UsuarioService
  ) {}

  onSubmit(
    event: Event,
    nombre: string,
    apellido: string,
    correo: string,
    contraseña: string,
    contraseñaConfirm: string
  ) {

    event.preventDefault();

    if (
      !nombre.trim() ||
      !apellido.trim() ||
      !correo.trim() ||
      !contraseña.trim() ||
      !contraseñaConfirm.trim()
    ) {
      alert('Por favor, llena todos los campos.');
      return;
    }

    this.usuario = {
      nombre: nombre.trim(),
      apellido: apellido.trim(),
      correo: correo.trim(),
      contraseña: contraseña,
      contraseñaConfirm: contraseñaConfirm
    };

    if (this.usuario.contraseña !== this.usuario.contraseñaConfirm) {
      alert('Las contraseñas no coinciden.');
      return;
    }

    if (contraseña.length < 8) {
      alert('La contraseña debe tener al menos 8 caracteres.');
      return;
    }

    this.cargando = true;

    const usuarioApi = {
      nombre: this.usuario.nombre,
      apellido: this.usuario.apellido,
      correo: this.usuario.correo,
      password: this.usuario.contraseña
    };

    this.usuarioService.registrarUsuario(usuarioApi).subscribe({

      next: (respuesta) => {

        console.log('Usuario registrado correctamente:', respuesta);

        alert(respuesta.mensaje || 'Usuario registrado correctamente.');

        this.cargando = false;
        this.router.navigate(['/formulario-login']);

      },

      error: (error) => {

        console.error('Error al registrar usuario:', error);

        this.cargando = false;

        if (error.status === 409) {
          alert('Ya existe una cuenta registrada con ese correo.');
        } 
        else if (error.status === 400) {
          alert(error.error?.detail || error.error?.message || 'Los datos enviados no son válidos.');
        } 
        else {
          alert('No se pudo completar el registro. Verifica que el servidor esté funcionando e intenta nuevamente.');
        }

      }

    });

  }
}
