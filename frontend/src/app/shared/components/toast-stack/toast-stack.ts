import { Component, inject } from '@angular/core';
import { ToastService } from '../../../core/services/toast.service';
import { Icon } from '../icon/icon';

@Component({
  selector: 'app-toast-stack',
  imports: [Icon],
  templateUrl: './toast-stack.html',
  styleUrl: './toast-stack.css',
})
export class ToastStack {
  readonly toastService = inject(ToastService);

  iconFor(kind: string): string {
    return kind === 'error' ? 'alert' : kind === 'success' ? 'check' : 'info';
  }
}
