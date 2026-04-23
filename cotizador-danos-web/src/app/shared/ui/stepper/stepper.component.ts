import { Component, Input } from '@angular/core';
import { CommonModule } from '@angular/common';

export interface WizardStep {
  label: string;
}

@Component({
  selector: 'ohs-stepper',
  standalone: true,
  imports: [CommonModule],
  templateUrl: './stepper.component.html',
  styles: [':host { display: block; }'],
})
export class StepperComponent {
  @Input() currentStep = 0;

  readonly steps: WizardStep[] = [
    { label: 'Asegurado' },
    { label: 'Ubicaciones' },
    { label: 'Coberturas' },
    { label: 'Prima' },
    { label: 'Folio' },
  ];

  stepState(index: number): 'done' | 'active' | '' {
    if (index < this.currentStep) return 'done';
    if (index === this.currentStep) return 'active';
    return '';
  }
}
