import { Component, Input, Output, EventEmitter, signal, computed, OnChanges, SimpleChanges } from '@angular/core';
import { FormsModule } from '@angular/forms';

@Component({
  selector: 'app-vigencia-section',
  standalone: true,
  imports: [FormsModule],
  templateUrl: './vigencia-section.component.html',
  styleUrl: './vigencia-section.component.css',
})
export class VigenciaSectionComponent implements OnChanges {
  @Input() fechaInicio: string = '';
  @Input() fechaFin: string = '';
  @Output() fechasChange = new EventEmitter<{ inicio: string; fin: string }>();

  readonly inicioLocal = signal('');
  readonly finLocal = signal('');

  readonly diasCobertura = computed(() => {
    const inicio = this.inicioLocal();
    const fin = this.finLocal();
    if (!inicio || !fin) return 0;
    const msPerDay = 1000 * 60 * 60 * 24;
    const diff = new Date(fin).getTime() - new Date(inicio).getTime();
    return Math.max(0, Math.round(diff / msPerDay));
  });

  readonly vigenciaCorta = computed(() => {
    const dias = this.diasCobertura();
    return dias > 0 && dias < 30;
  });

  readonly today = new Date().toISOString().split('T')[0];

  readonly minFechaFin = computed(() => {
    const inicio = this.inicioLocal();
    if (!inicio) return this.today;
    const d = new Date(inicio);
    d.setDate(d.getDate() + 30);
    return d.toISOString().split('T')[0];
  });

  ngOnChanges(changes: SimpleChanges): void {
    if (changes['fechaInicio'] && changes['fechaInicio'].currentValue !== this.inicioLocal()) {
      this.inicioLocal.set(changes['fechaInicio'].currentValue ?? '');
    }
    if (changes['fechaFin'] && changes['fechaFin'].currentValue !== this.finLocal()) {
      this.finLocal.set(changes['fechaFin'].currentValue ?? '');
    }
  }

  onInicioChange(value: string): void {
    this.inicioLocal.set(value);
    this.emitChange();
  }

  onFinChange(value: string): void {
    this.finLocal.set(value);
    this.emitChange();
  }

  private emitChange(): void {
    this.fechasChange.emit({
      inicio: this.inicioLocal(),
      fin: this.finLocal(),
    });
  }
}
