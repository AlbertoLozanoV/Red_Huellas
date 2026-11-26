
import { Component, inject, OnInit, ChangeDetectorRef } from '@angular/core';
import { Router } from '@angular/router';
import { Auth } from '../services/auth';
import { AdminService } from '../services/admin';
import { FormsModule } from '@angular/forms';
import { DatePipe } from '@angular/common';



@Component({
  selector: 'app-admin',
  imports: [FormsModule, DatePipe],
  templateUrl: './admin.html',
  styleUrl: './admin.css'
})
export class Admin implements OnInit {

  private auth = inject(Auth);
  private router = inject(Router);
  private adminService = inject(AdminService);
  private cdr = inject(ChangeDetectorRef);

  filtroSolicitud = 'TODAS';
solicitudSeleccionada: any = null;

busquedaSolicitud = '';

paginaAdopciones = 1;
tamanoPaginaAdopciones = 20;
totalPaginasAdopciones = 0;
totalAdopcionesBackend = 0;

cargandoAdopciones = false;

private temporizadorBusquedaAdopciones: any;

  usuario = this.auth.obtenerSesion();

  moduloActivo = 'Dashboard';

  reportes: any[] = [];
  // SOLICITUDES ARCO
solicitudesArco: any[] = [];

filtroArcoEstado = 'TODOS';
filtroArcoDerecho = 'TODOS';
busquedaArco = '';

solicitudArcoSeleccionada: any = null;

estadoArcoNuevo = '';
respuestaArcoNueva = '';

actualizandoSolicitudArco = false;

paginaArco = 1;
solicitudesArcoPorPagina = 20;

totalPaginasArcoBackend = 0;
totalSolicitudesArcoBackend = 0;
cargandoArco = false;

private temporizadorBusquedaArco: any;

  filtroReporteEstado = 'TODOS';
filtroReporteCondicion = 'TODAS';
busquedaReporte = '';
reporteSeleccionado: any = null;
estadoReporteNuevo = '';
actualizandoEstadoReporte = false;
paginaReportes = 1;
reportesPorPagina = 20;
totalPaginasReportesBackend = 0;
totalReportesBackend = 0;
cargandoReportes = false;

  animales: any[] = [];
  usuarios: any[] = [];
  solicitudes: any[] = [];
  paginaAnimales = 1;
tamanoPaginaAnimales = 20;
totalPaginasAnimales = 0;
totalAnimalesBackend = 0;
cargandoAnimales = false;

private temporizadorBusquedaAnimales: any;

  estadisticas = {
  totalAnimales: 0,
  totalUsuarios: 0,
  totalAdopciones: 0,
  totalReportes: 0
};

// Control de módulos ya cargados
private animalesCargados = false;
private especiesCargadas = false;
private adopcionesCargadas = false;
private reportesCargados = false;
private arcoCargado = false;
private usuariosCargados = false;
private personasCargadas = false;

  especies: any[] = [];
  razas: any[] = [];

  personas: any[] = [];


  busquedaAnimal = '';
  filtroEspecie = '';
  filtroCondicion = '';

  mostrarFormularioAnimal = false;
  modoEdicion = false;
  idAnimalEditando: number | null = null;

  animalForm: any = this.formularioVacio();

  modulos = [
    { nombre: 'Dashboard', icono: 'layout-dashboard' },
    { nombre: 'Animales', icono: 'paw-print' },
    { nombre: 'Adopciones', icono: 'clipboard-list' },
    { nombre: 'Reportes', icono: 'file-warning' },
    { nombre: 'Solicitudes ARCO', icono: 'shield-check' }
  ];

ngOnInit(): void {
  this.cargarEstadisticas();
}

  formularioVacio(): any {
    return {
      nombre: '',
      idEspecie: '',
      idRaza: '',
      sexo: '',
      edadAproximada: null,
      condicion: '',
      descripcion: ''
    };
  }


cargarEstadisticas(): void {
  this.adminService.obtenerEstadisticas().subscribe({
    next: datos => {
      this.estadisticas = datos;
      this.cdr.detectChanges();
    },
    error: error => {
      console.error('Error al cargar estadísticas:', error);
    }
  });
}


cargarEspecies(): void {

  if (this.especiesCargadas) return;

  this.adminService.obtenerEspecies().subscribe({
    next: datos => {
      this.especies = datos;
      this.especiesCargadas = true;
    },
    error: error => {
      console.error('Error al cargar especies:', error);
    }
  });
}

cargarAnimales(): void {
  if (this.animalesCargados) return;

  this.cargarPaginaAnimales(0);
}

cargarPaginaAnimales(pagina: number): void {
  this.cargandoAnimales = true;

  this.adminService.obtenerAnimalesAdmin(
    pagina,
    this.tamanoPaginaAnimales,
    this.filtroEspecie,
    this.filtroCondicion,
    this.busquedaAnimal
  ).subscribe({
    next: respuesta => {
      this.animales = respuesta.content;
      this.paginaAnimales = respuesta.number + 1;
      this.totalPaginasAnimales = respuesta.totalPages;
      this.totalAnimalesBackend = respuesta.totalElements;

      this.animalesCargados = true;
      this.cargandoAnimales = false;

      this.cdr.detectChanges();
    },
    error: error => {
      console.error('Error al cargar animales:', error);
      this.cargandoAnimales = false;
      this.cdr.detectChanges();
    }
  });
}

buscarAnimales(): void {
  clearTimeout(this.temporizadorBusquedaAnimales);

  this.temporizadorBusquedaAnimales = setTimeout(() => {
    this.cargarPaginaAnimales(0);
  }, 350);
}

reiniciarPaginaAnimales(): void {
  this.cargarPaginaAnimales(0);
}

cambiarPaginaAnimales(pagina: number): void {
  if (
    pagina < 1 ||
    pagina > this.totalPaginasAnimales ||
    pagina === this.paginaAnimales
  ) {
    return;
  }

  this.cargarPaginaAnimales(pagina - 1);
}

cargarDatosUsuarios(): void {

  if (!this.usuariosCargados) {

    this.adminService.obtenerUsuarios().subscribe({
      next: datos => {
        this.usuarios = datos;
        this.usuariosCargados = true;
        this.cdr.detectChanges();
      },
      error: error => {
        console.error('Error al cargar usuarios:', error);
      }
    });

  }

  if (!this.personasCargadas) {

    this.adminService.obtenerPersonas().subscribe({
      next: datos => {
        this.personas = datos;
        this.personasCargadas = true;
        this.cdr.detectChanges();
      },
      error: error => {
        console.error('Error al cargar personas:', error);
      }
    });

  }
}

cargarAdopciones(): void {
  if (this.adopcionesCargadas) return;

  this.cargarPaginaAdopciones(0);
}

cargarReportes(): void {
  this.cargarPaginaReportes(0);
}

cargarPaginaAdopciones(pagina: number): void {
  this.cargandoAdopciones = true;

  this.adminService.obtenerSolicitudesAdopcionAdmin(
    pagina,
    this.tamanoPaginaAdopciones,
    this.filtroSolicitud,
    this.busquedaSolicitud
  ).subscribe({
    next: respuesta => {

      // Si la página solicitada dejó de existir,
      // regresamos a la última página disponible.
      if (
        respuesta.totalPages > 0 &&
        pagina >= respuesta.totalPages
      ) {
        this.cargarPaginaAdopciones(respuesta.totalPages - 1);
        return;
      }

      this.solicitudes = respuesta.content;

      this.paginaAdopciones = respuesta.number + 1;
      this.totalPaginasAdopciones = respuesta.totalPages;
      this.totalAdopcionesBackend = respuesta.totalElements;

      this.adopcionesCargadas = true;
      this.cargandoAdopciones = false;

      this.cdr.detectChanges();
    },
    error: error => {
      console.error('Error al cargar solicitudes de adopción:', error);

      this.cargandoAdopciones = false;
      this.cdr.detectChanges();
    }
  });
}

filtrarSolicitudes(estado: string): void {
  this.filtroSolicitud = estado;
  this.cargarPaginaAdopciones(0);
}

buscarSolicitudesAdopcion(): void {
  clearTimeout(this.temporizadorBusquedaAdopciones);

  this.temporizadorBusquedaAdopciones = setTimeout(() => {
    this.cargarPaginaAdopciones(0);
  }, 350);
}

cambiarPaginaAdopciones(pagina: number): void {
  if (
    pagina < 0 ||
    pagina >= this.totalPaginasAdopciones ||
    this.cargandoAdopciones
  ) {
    return;
  }

  this.cargarPaginaAdopciones(pagina);
}


cargarPaginaReportes(pagina: number): void {
  if (this.cargandoReportes) return;

  this.cargandoReportes = true;

  this.adminService.obtenerReportesAdmin(
    pagina,
    this.reportesPorPagina,
    this.filtroReporteEstado,
    this.filtroReporteCondicion,
    this.busquedaReporte
  ).subscribe({
    next: respuesta => {
      this.reportes = respuesta.content;

      this.paginaReportes = respuesta.number + 1;
      this.totalPaginasReportesBackend = respuesta.totalPages;
      this.totalReportesBackend = respuesta.totalElements;

      this.reportesCargados = true;
      this.cargandoReportes = false;

      this.cdr.detectChanges();
    },
    error: error => {
      console.error('Error al cargar reportes:', error);
      this.cargandoReportes = false;

      alert('No se pudieron cargar los reportes.');
    }
  });
}


cargarSolicitudesArco(): void {
  this.cargarPaginaArco(0);
}

cargarPaginaArco(pagina: number): void {
  if (this.cargandoArco) return;

  this.cargandoArco = true;

  this.adminService.obtenerSolicitudesArcoAdmin(
    pagina,
    this.solicitudesArcoPorPagina,
    this.filtroArcoEstado,
    this.filtroArcoDerecho,
    this.busquedaArco
  ).subscribe({
    next: respuesta => {
      this.solicitudesArco = respuesta.content;

      this.paginaArco = respuesta.number + 1;
      this.totalPaginasArcoBackend = respuesta.totalPages;
      this.totalSolicitudesArcoBackend = respuesta.totalElements;

      this.arcoCargado = true;
      this.cargandoArco = false;

      // Cargar datos auxiliares para mostrar nombres de usuarios.
      this.cargarDatosUsuarios();

      this.cdr.detectChanges();
    },
    error: error => {
      console.error('Error al cargar solicitudes ARCO:', error);
      this.cargandoArco = false;

      alert('No se pudieron cargar las solicitudes ARCO.');
    }
  });
}

seleccionarModulo(nombre: string): void {

  this.moduloActivo = nombre;

  switch (nombre) {

    case 'Animales':
      this.cargarAnimales();
      this.cargarEspecies();
      break;

    case 'Adopciones':
      this.cargarAdopciones();
      break;

    case 'Reportes':
      this.cargarReportes();
      break;

    case 'Solicitudes ARCO':
      this.cargarSolicitudesArco();
      break;

  }

}


get animalesFiltrados(): any[] {
  return this.animales;
}

  cambiarEspecie(): void {
    this.animalForm.idRaza = '';
    this.razas = [];

    if (!this.animalForm.idEspecie) return;

    this.adminService.obtenerRazasPorEspecie(
      Number(this.animalForm.idEspecie)
    ).subscribe({
      next: datos => this.razas = datos,
      error: error => console.error('Error al cargar razas:', error)
    });
  }

  abrirFormularioAnimal(): void {
    this.modoEdicion = false;
    this.idAnimalEditando = null;
    this.animalForm = this.formularioVacio();
    this.razas = [];
    this.mostrarFormularioAnimal = true;
  }

  editarAnimal(animal: any): void {
    this.modoEdicion = true;
    this.idAnimalEditando = animal.idAnimal;

    this.animalForm = {
      nombre: animal.nombre || '',
      idEspecie: animal.idEspecie ?? '',
      idRaza: animal.idRaza ?? '',
      sexo: animal.sexo || '',
      edadAproximada: animal.edadAproximada ?? null,
      condicion: animal.condicion || '',
      descripcion: animal.descripcion || ''
    };

    this.mostrarFormularioAnimal = true;

    if (this.animalForm.idEspecie) {
      this.adminService.obtenerRazasPorEspecie(
        Number(this.animalForm.idEspecie)
      ).subscribe({
        next: datos => this.razas = datos,
        error: error => console.error('Error al cargar razas:', error)
      });
    }
  }


guardarAnimal(): void {
  const esEdicion = this.modoEdicion;
  const id = this.idAnimalEditando;

  const animal = {
    ...this.animalForm,
    idEspecie: Number(this.animalForm.idEspecie),
    idRaza: this.animalForm.idRaza
      ? Number(this.animalForm.idRaza)
      : null,
    edadAproximada:
      this.animalForm.edadAproximada === '' ||
      this.animalForm.edadAproximada === null
        ? null
        : Number(this.animalForm.edadAproximada)
  };

  if (esEdicion && id !== null) {

    // ACTUALIZAR ANIMAL
    this.adminService.actualizarAnimal(id, animal).subscribe({
      next: () => {
        console.log('PUT exitoso. ID:', id);

        this.cerrarFormularioAnimal();

        this.cargarPaginaAnimales(this.paginaAnimales - 1);

        alert('Animal actualizado correctamente.');
      },
      error: error => {
        console.error('ERROR AL ACTUALIZAR:', error);
        console.log('STATUS:', error.status);
        console.log('RESPUESTA:', error.error);

        alert('No se pudo actualizar el animal.');
      }
    });

  } else {

    // REGISTRAR ANIMAL
    this.adminService.crearAnimal(animal).subscribe({
      next: () => {
        console.log('Animal registrado correctamente.');

        this.cerrarFormularioAnimal();

        // Volvemos a la primera página para mostrar el nuevo registro.
        this.cargarPaginaAnimales(0);

        alert('Animal registrado correctamente.');
      },
      error: error => {
        console.error('ERROR AL REGISTRAR:', error);
        console.log('STATUS:', error.status);
        console.log('RESPUESTA:', error.error);

        alert('No se pudo registrar el animal.');
      }
    });

  }
}



eliminarAnimal(animal: any): void {
  const confirmar = confirm(
    `¿Seguro que deseas eliminar a ${animal.nombre}?`
  );

  if (!confirmar) return;

  this.adminService.eliminarAnimal(animal.idAnimal).subscribe({
    next: () => {
      console.log('Animal eliminado. ID:', animal.idAnimal);

      // Actualizamos la página actual desde el backend.
      const paginaActual = this.paginaAnimales - 1;

      this.totalAnimalesBackend--;

      // Si eliminamos el último registro de la última página,
      // retrocedemos una página.
      const paginaDestino =
        this.animales.length === 1 && paginaActual > 0
          ? paginaActual - 1
          : paginaActual;

      this.cargarPaginaAnimales(paginaDestino);

      alert('Animal eliminado correctamente.');
    },
    error: error => {
      console.error('ERROR AL ELIMINAR:', error);

      const mensaje = error.error?.detail ||
        error.error?.message ||
        (error.status === 409
          ? 'No se puede eliminar porque tiene solicitudes de adopción relacionadas.'
          : 'No se pudo eliminar el animal.');

      alert(mensaje);
    }
  });
}


  cerrarFormularioAnimal(): void {
    this.mostrarFormularioAnimal = false;
    this.modoEdicion = false;
    this.idAnimalEditando = null;
    this.animalForm = this.formularioVacio();
    this.razas = [];
  }

  cerrarSesion(): void {
    this.auth.cerrarSesion();
    this.router.navigate(['/']);
  }

get solicitudesFiltradas() {
  return this.solicitudes;
}

obtenerNombreUsuario(idUsuario: number): string {
  const usuario = this.usuarios.find(
    u => u.idUsuario === idUsuario
  );

  if (!usuario) return `Usuario #${idUsuario}`;

  const persona = this.personas.find(
    p => p.idPersona === usuario.idPersona
  );

  if (!persona) return `Usuario #${idUsuario}`;

  return `${persona.nombre} ${persona.apellido}`;
}

obtenerNombreAnimal(idAnimal: number): string {
  const animal = this.animales.find(
    a => a.idAnimal === idAnimal
  );

  return animal?.nombre || `Animal #${idAnimal}`;
}

verSolicitud(solicitud: any) {
  this.solicitudSeleccionada = solicitud;
}

cerrarSolicitud() {
  this.solicitudSeleccionada = null;
}



cambiarEstadoSolicitud(
  solicitud: any,
  nuevoEstado: string
): void {

  const datosActualizados = {
    ...solicitud,
    estadoSolicitud: nuevoEstado
  };

  this.adminService.actualizarSolicitudAdopcion(
    solicitud.idSolicitud,
    datosActualizados
  ).subscribe({
    next: () => {
      this.solicitudSeleccionada = null;

      // Actualizamos únicamente la página actual.
      this.cargarPaginaAdopciones(this.paginaAdopciones - 1);
    },
    error: error => {
      console.error('Error al actualizar la solicitud:', error);
    }
  });
}


get reportesFiltrados(): any[] {
  return this.reportes;
}



get reportesPaginados(): any[] {
  return this.reportesFiltrados;
}

get totalPaginasReportes(): number {
  return this.totalPaginasReportesBackend;
}

cambiarPaginaReportes(pagina: number): void {

  if (
    pagina < 1 ||
    pagina > this.totalPaginasReportesBackend ||
    pagina === this.paginaReportes
  ) {
    return;
  }

  this.cargarPaginaReportes(pagina - 1);
}

reiniciarPaginaReportes(): void {
  this.cargarPaginaReportes(0);
}


get reportesPendientes(): number {
  return this.reportes.filter(
    r => r.estadoReporte === 'PENDIENTE'
  ).length;
}

get reportesEnRevision(): number {
  return this.reportes.filter(
    r => r.estadoReporte === 'EN_REVISION'
  ).length;
}

get reportesAtendidos(): number {
  return this.reportes.filter(
    r => r.estadoReporte === 'ATENDIDO'
  ).length;
}

verReporte(reporte: any): void {
  this.reporteSeleccionado = reporte;
  this.estadoReporteNuevo = reporte.estadoReporte;
}

cerrarReporte(): void {
  this.reporteSeleccionado = null;
  this.estadoReporteNuevo = '';
}

guardarEstadoReporte(): void {

  if (!this.reporteSeleccionado || this.actualizandoEstadoReporte) {
    return;
  }

  const id = this.reporteSeleccionado.idReporte;
  const nuevoEstado = this.estadoReporteNuevo;

  if (!nuevoEstado) {
    alert('Selecciona un estado.');
    return;
  }

  if (nuevoEstado === this.reporteSeleccionado.estadoReporte) {
    alert('El reporte ya tiene ese estado.');
    return;
  }

  if (!confirm(`¿Cambiar el estado del reporte #${id} a ${nuevoEstado.replace('_', ' ')}?`)) {
    return;
  }

  this.actualizandoEstadoReporte = true;

  this.adminService.actualizarEstadoReporte(id, nuevoEstado).subscribe({

    next: respuesta => {

      console.log('Estado actualizado:', respuesta);

      // Actualizar el reporte en el arreglo
      this.reportes = this.reportes.map(reporte =>
        Number(reporte.idReporte) === Number(id)
          ? { ...reporte, estadoReporte: respuesta.estadoReporte }
          : reporte
      );

      // Actualizar el reporte seleccionado del modal
      this.reporteSeleccionado = {
        ...this.reporteSeleccionado,
        estadoReporte: respuesta.estadoReporte
      };

      this.estadoReporteNuevo = respuesta.estadoReporte;

      this.actualizandoEstadoReporte = false;

      this.cdr.detectChanges();

      alert('Estado del reporte actualizado correctamente.');
    },

    error: error => {

      console.error('ERROR AL ACTUALIZAR REPORTE:', error);
      console.log('STATUS:', error.status);
      console.log('RESPUESTA:', error.error);

      this.actualizandoEstadoReporte = false;

      alert('No se pudo actualizar el estado del reporte.');
    }
  });
}

// ==========================================
// SOLICITUDES ARCO
// ==========================================

get solicitudesArcoFiltradas(): any[] {
  return this.solicitudesArco;
}

get solicitudesArcoPaginadas(): any[] {
  return this.solicitudesArco;
}

get totalPaginasArco(): number {
  return this.totalPaginasArcoBackend;
}

get solicitudesArcoPendientes(): number {
  return this.solicitudesArco.filter(
    s => s.estado === 'PENDIENTE'
  ).length;
}

get solicitudesArcoEnRevision(): number {
  return this.solicitudesArco.filter(
    s => s.estado === 'EN_REVISION'
  ).length;
}

get solicitudesArcoAtendidas(): number {
  return this.solicitudesArco.filter(
    s => s.estado === 'ATENDIDA'
  ).length;
}

get solicitudesArcoRechazadas(): number {
  return this.solicitudesArco.filter(
    s => s.estado === 'RECHAZADA'
  ).length;
}

cambiarPaginaArco(pagina: number): void {
  if (
    pagina < 1 ||
    pagina > this.totalPaginasArcoBackend ||
    pagina === this.paginaArco
  ) {
    return;
  }

  this.cargarPaginaArco(pagina - 1);
}

reiniciarPaginaArco(): void {
  this.cargarPaginaArco(0);
}

verSolicitudArco(solicitud: any): void {
  this.solicitudArcoSeleccionada = solicitud;
  this.estadoArcoNuevo = solicitud.estado;
  this.respuestaArcoNueva = solicitud.respuesta || '';
}

cerrarSolicitudArco(): void {
  this.solicitudArcoSeleccionada = null;
  this.estadoArcoNuevo = '';
  this.respuestaArcoNueva = '';
}

guardarRespuestaArco(): void {

  if (!this.solicitudArcoSeleccionada || this.actualizandoSolicitudArco) {
    return;
  }

  const id = this.solicitudArcoSeleccionada.idSolicitudArco;
  const nuevoEstado = this.estadoArcoNuevo;
  const respuesta = this.respuestaArcoNueva.trim();

  if (!nuevoEstado) {
    alert('Selecciona un estado.');
    return;
  }

  if (
    (nuevoEstado === 'ATENDIDA' || nuevoEstado === 'RECHAZADA') &&
    !respuesta
  ) {
    alert('Debes escribir una respuesta para finalizar la solicitud.');
    return;
  }

  if (
    nuevoEstado === this.solicitudArcoSeleccionada.estado &&
    respuesta === (this.solicitudArcoSeleccionada.respuesta || '')
  ) {
    alert('No has realizado ningún cambio.');
    return;
  }

  if (!confirm(`¿Guardar los cambios de la solicitud ARCO #${id}?`)) {
    return;
  }

  this.actualizandoSolicitudArco = true;

  this.adminService.responderSolicitudArco(
    id,
    nuevoEstado,
    respuesta
  ).subscribe({

    next: actualizada => {

      this.solicitudesArco = this.solicitudesArco.map(solicitud =>
        Number(solicitud.idSolicitudArco) === Number(id)
          ? { ...actualizada }
          : solicitud
      );

      this.solicitudArcoSeleccionada = { ...actualizada };

      this.estadoArcoNuevo = actualizada.estado;
      this.respuestaArcoNueva = actualizada.respuesta || '';

      this.actualizandoSolicitudArco = false;

      this.cdr.detectChanges();

      alert('Solicitud ARCO actualizada correctamente.');
    },

    error: error => {

      console.error('ERROR AL ACTUALIZAR SOLICITUD ARCO:', error);
      console.log('STATUS:', error.status);
      console.log('RESPUESTA:', error.error);

      this.actualizandoSolicitudArco = false;

      alert('No se pudo actualizar la solicitud ARCO.');
    }
  });
}

buscarSolicitudesArco(): void {
  clearTimeout(this.temporizadorBusquedaArco);

  this.temporizadorBusquedaArco = setTimeout(() => {
    this.cargarPaginaArco(0);
  }, 350);
}

private temporizadorBusquedaReporte: any;

buscarReportes(): void {
  clearTimeout(this.temporizadorBusquedaReporte);

  this.temporizadorBusquedaReporte = setTimeout(() => {
    this.cargarPaginaReportes(0);
  }, 350);
}

}
