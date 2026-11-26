import { Component, inject } from '@angular/core';
import { ActivatedRoute, Router } from '@angular/router';
import { adopcionInterfaz } from '../../models/adopcionInterfaz';
import { Auth } from '../../services/auth';
import { UsuarioService } from '../../services/usuario_service';

@Component({
  imports: [],
  selector: 'app-form-adop',
  styleUrl: './form-adop.css',
  templateUrl: './form-adop.html',
})
export class FormAdop {

  private route = inject(ActivatedRoute);
  private router = inject(Router);
  private auth = inject(Auth);
  private usuarioService = inject(UsuarioService);

  animal: string = '';
  imagenAnimal: string = '';

  ngOnInit(): void {

    this.route.paramMap.subscribe(params => {

      this.animal = params.get('animal') || '';

      switch (this.animal.toLowerCase()) {

        case 'coffe':
          this.imagenAnimal =
            'https://images.dog.ceo/breeds/retriever-golden/n02099601_3004.jpg';
          break;

        case 'dug':
          this.imagenAnimal =
            'https://cdn0.uncomo.com/es/posts/3/4/4/basset_hound_55443_0_600.jpg';
          break;

        case 'luna':
          this.imagenAnimal =
            'https://images.dog.ceo/breeds/beagle/n02088364_11136.jpg';
          break;

        default:
          this.imagenAnimal = '';
          break;
      }

    });

  }


onSubmit(
  event: Event,
  txtNombre: string,
  txtEdad: string,
  txtCorreo: string,
  txtTelefono: string,
  txtDireccion: string,
  txtAnimales: string,
  txtTipoAnimales: string,
  txtMotivo: string,
  txtGastos: string
): void {

  event.preventDefault();
  event.stopPropagation();

  if (!this.auth.estaLogueado()) {
    alert('Debes iniciar sesión para poder postularte para adoptar a un animal.');
    this.router.navigate(['/formulario-login']);
    return;
  }

  if (
    !txtNombre.trim() ||
    !txtEdad.trim() ||
    !txtCorreo.trim() ||
    !txtTelefono.trim() ||
    !txtDireccion.trim() ||
    !txtMotivo.trim()
  ) {
    alert('Por favor, llena todos los campos antes de enviar tu solicitud de adopción.');
    return;
  }

  const edad = Number(txtEdad);

  if (isNaN(edad) || edad <= 0) {
    alert('Por favor, ingresa una edad válida.');
    return;
  }

  const sesion = this.auth.obtenerSesion();

  if (!sesion?.idUsuario) {
    alert('No se pudo identificar tu sesión. Inicia sesión nuevamente.');
    this.router.navigate(['/formulario-login']);
    return;
  }

  const animales: Record<string, number> = {
    coffe: 6104,
    dug: 6105,
    luna: 6106
  };

  const idAnimal = animales[this.animal.toLowerCase()];

  if (!idAnimal) {
    alert('No se pudo identificar al animal seleccionado.');
    return;
  }

const solicitud = {
  idUsuario: sesion.idUsuario,
  idAnimal: idAnimal,
  direccion: txtDireccion.trim(),
  tieneAnimales: txtAnimales === 'si',
  tipoAnimales: txtAnimales === 'si' ? txtTipoAnimales.trim() : '',
  motivo: txtMotivo.trim(),
  puedeCubrirGastos: txtGastos === 'si'
};

  this.usuarioService.crearSolicitudAdopcion(solicitud).subscribe({
    next: (respuesta) => {

      this.auth.registrarAdopcion(this.animal);

      alert(
        `¡Te has postulado para adoptar a ${this.animal.toUpperCase()}! 🐶\n\n` +
        'Hemos recibido correctamente tu solicitud de adopción.'
      );

      console.log('Solicitud registrada:', respuesta);

      this.router.navigate(['/']);
    },

    error: (error) => {
      console.error('Error al registrar solicitud:', error);

      const mensaje = error.error?.message ||
        'No se pudo registrar tu solicitud. Inténtalo nuevamente.';

      alert(mensaje);
    }
  });
}


}