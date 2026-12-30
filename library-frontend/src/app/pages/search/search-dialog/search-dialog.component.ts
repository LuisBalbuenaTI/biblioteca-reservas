import { Component, inject } from '@angular/core';
import { DatePipe } from '@angular/common';
import { MAT_DIALOG_DATA, MatDialogModule } from '@angular/material/dialog';
import { MatButtonModule } from '@angular/material/button';
import { MatListModule } from '@angular/material/list';
import { MatIconModule } from '@angular/material/icon';
import { Reservation } from '../../../model/reservation';

// Detalle de solo lectura: la reserva ya trae cliente y libros
@Component({
  imports: [
    DatePipe,
    MatDialogModule,
    MatButtonModule,
    MatListModule,
    MatIconModule
  ],
  selector: 'app-search-dialog',
  styleUrl: './search-dialog.component.css',
  templateUrl: './search-dialog.component.html',
})
export class SearchDialogComponent {

  protected readonly reservation = inject<Reservation>(MAT_DIALOG_DATA);
}
