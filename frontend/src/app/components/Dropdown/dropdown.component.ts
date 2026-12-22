import { Component, Input } from '@angular/core';

@Component({
  selector: 'app-dropdown',
  standalone: true,
  templateUrl: './dropdown.component.html',
  styleUrl: './dropdown.component.scss'
})
export class DropdownComponent {

  @Input() placeholder = 'Sélectionner une option';
  @Input() options: string[] = [];
  @Input() disabled = false;
  @Input() value = '';

}