import { ComponentFixture, TestBed } from '@angular/core/testing';
import { SolicitudesArco } from './solicitudes-arco';

describe('SolicitudesArco', () => {
  let component: SolicitudesArco;
  let fixture: ComponentFixture<SolicitudesArco>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [SolicitudesArco],
    }).compileComponents();

    fixture = TestBed.createComponent(SolicitudesArco);
    component = fixture.componentInstance;
    await fixture.whenStable();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
