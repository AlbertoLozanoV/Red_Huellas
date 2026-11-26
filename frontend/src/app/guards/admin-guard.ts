
import { inject } from '@angular/core';
import { CanActivateFn, Router } from '@angular/router';
import { Auth } from '../services/auth';

export const adminGuard: CanActivateFn = () => {

  const auth = inject(Auth);
  const router = inject(Router);

  // Comprobar si existe una sesión
  if (!auth.estaLogueado()) {
    return router.createUrlTree(['/formulario-login']);
  }

  // Obtener el usuario de la sesión
  const usuario = auth.obtenerSesion();

  // Comprobar si tiene rol de administrador
  if (Number(usuario?.idRol) !== 2) {
    return router.createUrlTree(['/']);
  }

  return true;
};
