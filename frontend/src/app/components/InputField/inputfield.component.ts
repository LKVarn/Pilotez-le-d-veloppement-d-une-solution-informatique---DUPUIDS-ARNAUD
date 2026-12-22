import { Component, Input } from '@angular/core';

@Component({
  selector: 'app-input',
  standalone: true,
  templateUrl: './input.component.html',
  styleUrl: './input.component.scss'
})
export class InputComponent {

  @Input() type: 'text' | 'email' | 'password' | 'number' = 'text';
  @Input() placeholder = 'Optionnel';
  @Input() value = '';
  @Input() required = false;
  @Input() disabled = false;

}