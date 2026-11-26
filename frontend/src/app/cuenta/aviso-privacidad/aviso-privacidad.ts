
import { Component } from '@angular/core';
import { Router } from '@angular/router';

@Component({
  selector: 'app-aviso-privacidad',
  standalone: true,
  imports: [],
  styleUrl: './aviso-privacidad.css',
  templateUrl: './aviso-privacidad.html',
})
export class AvisoPrivacidad {

  constructor(private router: Router) {}

  regresar(): void {
    this.router.navigate(['/']);
  }
}
