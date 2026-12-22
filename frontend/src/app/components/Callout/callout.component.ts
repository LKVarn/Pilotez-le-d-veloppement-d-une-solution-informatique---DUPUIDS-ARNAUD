import { ChangeDetectionStrategy, Component, Input } from '@angular/core';
import { NgIf } from '@angular/common';

export type CalloutVariant = 'info' | 'warning' | 'error';

@Component({
  selector: 'app-callout',
  standalone: true,
  imports: [NgIf],
  templateUrl: './callout.component.html',
  styleUrl: './callout.component.css',
  changeDetection: ChangeDetectionStrategy.OnPush,
})
export class CalloutComponent {
  @Input() variant: CalloutVariant = 'info';
  @Input() label = 'Label';
}