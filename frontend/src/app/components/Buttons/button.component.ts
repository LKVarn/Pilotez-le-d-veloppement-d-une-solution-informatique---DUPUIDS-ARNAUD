import { ChangeDetectionStrategy, Component, Input } from '@angular/core';
import { NgIf, NgTemplateOutlet } from '@angular/common';

export type ButtonVariant = 'primary' | 'outline' | 'blank' | 'black';
export type ButtonSize = 'large' | 'etroit';

@Component({
  selector: 'app-button',
  standalone: true,
  imports: [NgIf, NgTemplateOutlet],
  templateUrl: './button.component.html',
  styleUrl: './button.component.css',
  changeDetection: ChangeDetectionStrategy.OnPush,
})
export class ButtonComponent {
  @Input() label = 'Téléverser';
  @Input() variant: ButtonVariant = 'primary';
  @Input() size: ButtonSize = 'large';
  @Input() type: 'button' | 'submit' | 'reset' = 'button';
  @Input() disabled = false;
  @Input() showIcons = true;
}