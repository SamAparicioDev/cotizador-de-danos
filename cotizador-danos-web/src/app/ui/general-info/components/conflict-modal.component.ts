import { Component, Input, Output, EventEmitter } from '@angular/core';
import { CommonModule } from '@angular/common';

@Component({
  selector: 'app-conflict-modal',
  standalone: true,
  imports: [CommonModule],
  templateUrl: './conflict-modal.component.html',
  styleUrl: './conflict-modal.component.css',
})
export class ConflictModalComponent {
  @Input() isOpen = false;
  @Output() reload = new EventEmitter<void>();
  @Output() cancel = new EventEmitter<void>();

  onReload(): void {
    this.reload.emit();
  }

  onCancel(): void {
    this.cancel.emit();
  }
}
