import { Routes } from '@angular/router';

import { Inicio } from './inicio/inicio';
import { FormCompleto1 } from './Formularios/form-completo1/form-completo1';
import { FormCompleto2 } from './Reporte/form-completo2/form-completo2';
import { Login } from './login/login/login';
import { Adopcion } from './Adopcion/adopcion/adopcion';
import { CrearCuenta } from './crear-cuenta/cuenta/crear-cuenta';
import { guestGuard } from './guards/guest-guard';
import { Casos } from './casos/casos';
import { Ejemplo } from './ejemplo/ejemplo';
import { authGuard } from './guards/auth-guard';
import { Admin } from './admin/admin';
import { adminGuard } from './guards/admin-guard';
import { CambiarPassword } from './cuenta/cambiar-password/cambiar-password';
import { AvisoPrivacidad } from './cuenta/aviso-privacidad/aviso-privacidad';
import { SolicitudesArco } from './cuenta/solicitudes-arco/solicitudes-arco';
import { RecuperarPassword } from './cuenta/recuperar-password/recuperar-password';
import { RestablecerPassword } from './cuenta/restablecer-password/restablecer-password';

export const routes: Routes = [

  {
    path: '',
    component: Inicio,
    pathMatch: 'full'
  },

{
  path: 'formulario-albergue',
  component: FormCompleto1,
  canActivate: [authGuard]
},

  {
    path: 'formulario-reporte',
    component: FormCompleto2
  },

  {
    path: 'formulario-login',
    component: Login,
    canActivate: [guestGuard]
  },

{
  path: 'formulario-adopcion/:animal',
  component: Adopcion,
  canActivate: [authGuard]
},

  {
    path: 'formulario-CrearCuenta',
    component: CrearCuenta,
    canActivate: [guestGuard]
  },

  {
  path: 'caso/:id',
  component: Casos
},
{
  path: 'ejemplo',
  component: Ejemplo
},
{
  path: 'admin',
  component: Admin,
  canActivate: [adminGuard]
},
{
  path: 'cuenta/cambiar-password',
  component: CambiarPassword,
  canActivate: [authGuard]
},
{
  path: 'cuenta/aviso-privacidad',
  component: AvisoPrivacidad,
  canActivate: [authGuard]
},
{
  path: 'cuenta/solicitudes-arco',
  component: SolicitudesArco,
  canActivate: [authGuard]
},
{
  path: 'cuenta/recuperar-password',
  component: RecuperarPassword,
  canActivate: [guestGuard]
},
{
  path: 'cuenta/restablecer-password',
  component: RestablecerPassword
},
];