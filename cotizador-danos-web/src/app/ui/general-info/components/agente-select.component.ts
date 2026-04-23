import { Component, Input, Output, EventEmitter } from '@angular/core';
import { CommonModule } from '@angular/common';
import { AgentModel } from '../../../domain/general-info/model/datos-generales.model';

@Component({
  selector: 'app-agente-select',
  standalone: true,
  imports: [CommonModule],
  templateUrl: './agente-select.component.html',
  styleUrl: './agente-select.component.css',
})
export class AgenteSelectComponent {
  @Input() agentes: AgentModel[] = [];
  @Input() value: string = '';
  @Input() loading = false;
  @Input() errorMsg = '';
  @Output() valueChange = new EventEmitter<string>();
  @Output() retryLoad = new EventEmitter<void>();

  onChange(event: Event): void {
    const select = event.target as HTMLSelectElement;
    this.valueChange.emit(select.value);
  }

  onRetry(): void {
    this.retryLoad.emit();
  }
}
