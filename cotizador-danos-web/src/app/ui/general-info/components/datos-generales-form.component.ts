import { Component, Input, Output, EventEmitter, OnChanges, SimpleChanges, signal } from '@angular/core';
import { ReactiveFormsModule, FormBuilder, FormGroup, Validators, AbstractControl, ValidationErrors } from '@angular/forms';
import { CotizacionModel } from '../../../domain/cotizacion/cotizacion.model';
import { AgentModel, DatosGeneralesRequest, TipoIdentificacion } from '../../../domain/general-info/model/datos-generales.model';
import { AgenteSelectComponent } from './agente-select.component';
import { VigenciaSectionComponent } from './vigencia-section.component';

function cedulaValidator(control: AbstractControl): ValidationErrors | null {
  const value = (control.value ?? '').replace(/\D/g, '');
  if (!value) return null;
  return value.length >= 8 && value.length <= 10 ? null : { cedula: true };
}

function nitValidator(control: AbstractControl): ValidationErrors | null {
  const value = (control.value ?? '').replace(/\D/g, '');
  if (!value) return null;
  return value.length === 9 ? null : { nit: true };
}

@Component({
  selector: 'app-datos-generales-form',
  standalone: true,
  imports: [ReactiveFormsModule, AgenteSelectComponent, VigenciaSectionComponent],
  templateUrl: './datos-generales-form.component.html',
  styleUrl: './datos-generales-form.component.css',
})
export class DatosGeneralesFormComponent implements OnChanges {
  @Input() cotizacion: CotizacionModel | null = null;
  @Input() agentes: AgentModel[] = [];
  @Input() agentesLoading = false;
  @Input() agentesError = '';
  @Input() saving = false;
  @Output() save = new EventEmitter<DatosGeneralesRequest>();
  @Output() retryLoadAgentes = new EventEmitter<void>();

  readonly agenteId = signal('');
  readonly fechaInicio = signal('');
  readonly fechaFin = signal('');

  form: FormGroup;

  constructor(private fb: FormBuilder) {
    this.form = this.fb.group({
      nombreAsegurado: ['', [Validators.required, Validators.minLength(2)]],
      tipoIdentificacion: ['CEDULA', [Validators.required]],
      numeroIdentificacion: ['', [Validators.required, this.identificationValidator.bind(this)]],
      domicilio: ['', [Validators.required, Validators.minLength(5)]],
    });

    this.form.get('tipoIdentificacion')?.valueChanges.subscribe(() => {
      this.form.get('numeroIdentificacion')?.updateValueAndValidity();
    });
  }

  ngOnChanges(changes: SimpleChanges): void {
    if (changes['cotizacion'] && this.cotizacion) {
      // Reset form when cotizacion changes (e.g. after conflict reload)
      this.form.patchValue({ tipoIdentificacion: 'CEDULA' });
    }
  }

  private identificationValidator(control: AbstractControl): ValidationErrors | null {
    const tipo = this.form?.get('tipoIdentificacion')?.value as TipoIdentificacion;
    if (tipo === 'NIT') return nitValidator(control);
    return cedulaValidator(control);
  }

  get tipoId(): TipoIdentificacion {
    return this.form.get('tipoIdentificacion')?.value ?? 'CEDULA';
  }

  get formInvalid(): boolean {
    return this.form.invalid || !this.agenteId() || !this.fechaInicio() || !this.fechaFin();
  }

  onAgenteChange(id: string): void {
    this.agenteId.set(id);
  }

  onFechasChange(fechas: { inicio: string; fin: string }): void {
    this.fechaInicio.set(fechas.inicio);
    this.fechaFin.set(fechas.fin);
  }

  onRetryAgentes(): void {
    this.retryLoadAgentes.emit();
  }

  onSubmit(): void {
    if (this.form.invalid || !this.agenteId() || !this.fechaInicio() || !this.fechaFin()) {
      this.form.markAllAsTouched();
      return;
    }

    const raw = this.form.value;
    const request: DatosGeneralesRequest = {
      nombreAsegurado: raw.nombreAsegurado.trim(),
      tipoIdentificacion: raw.tipoIdentificacion as TipoIdentificacion,
      numeroIdentificacion: (raw.numeroIdentificacion as string).replace(/\D/g, ''),
      domicilio: raw.domicilio.trim(),
      agenteId: this.agenteId(),
      fechaInicio: this.fechaInicio(),
      fechaFin: this.fechaFin(),
      version: this.cotizacion?.version ?? 0,
    };

    this.save.emit(request);
  }

  fieldHasError(field: string, error?: string): boolean {
    const ctrl = this.form.get(field);
    if (!ctrl?.invalid || !ctrl.touched) return false;
    return error ? ctrl.hasError(error) : true;
  }
}
