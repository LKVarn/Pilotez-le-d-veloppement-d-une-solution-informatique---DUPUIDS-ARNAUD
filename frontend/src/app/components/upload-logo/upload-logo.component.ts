import { ChangeDetectionStrategy, Component, EventEmitter, Input, Output } from '@angular/core';

@Component({
  selector: 'app-upload-logo',
  standalone: true,
  templateUrl: './upload-logo.component.html',
  styleUrl: './upload-logo.component.css',
  changeDetection: ChangeDetectionStrategy.OnPush,
})
export class UploadLogoComponent {
  @Input() ariaLabel = 'Téléverser un fichier';
  @Output() uploadClick = new EventEmitter<MouseEvent>();

  onClick(event: MouseEvent): void {
    this.uploadClick.emit(event);
  }
}