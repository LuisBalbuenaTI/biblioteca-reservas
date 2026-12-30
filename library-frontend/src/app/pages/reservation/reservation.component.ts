import { Component, effect, inject, viewChild } from '@angular/core';
import { DatePipe } from '@angular/common';
import { MatTableDataSource, MatTableModule } from '@angular/material/table';
import { MatButtonModule } from '@angular/material/button';
import { MatIconModule } from '@angular/material/icon';
import { MatPaginator, MatPaginatorModule } from '@angular/material/paginator';
import { MatDialog } from '@angular/material/dialog';
import { MatSnackBar, MatSnackBarModule } from '@angular/material/snack-bar';
import { RouterLink } from '@angular/router';
import { filter, switchMap, tap } from 'rxjs';
import { Reservation } from '../../model/reservation';
import { ReservationService } from '../../services/reservation.service';
import { ReservationStore } from '../../store/reservation.store';
import { ConfirmDialogComponent } from '../../shared/components/confirm-dialog/confirm-dialog.component';
import { SearchDialogComponent } from '../search/search-dialog/search-dialog.component';

// Listado de todas las reservas realizadas: fecha, cliente y libros
@Component({
  imports: [
    DatePipe,
    MatTableModule,
    MatButtonModule,
    MatIconModule,
    MatPaginatorModule,
    MatSnackBarModule,
    RouterLink
  ],
  providers: [ReservationStore],
  selector: 'app-reservation',
  styleUrl: './reservation.component.css',
  templateUrl: './reservation.component.html',
})
export class ReservationComponent {

  private readonly reservationService = inject(ReservationService);
  private readonly reservationStore = inject(ReservationStore);
  private readonly dialog = inject(MatDialog);
  private readonly snackBar = inject(MatSnackBar);

  protected readonly dataSource = new MatTableDataSource<Reservation>();
  protected readonly displayedColumns: string[] = ['idReservation', 'date', 'client', 'books', 'actions'];
  protected readonly $paginator = viewChild(MatPaginator);

  constructor() {
    effect(() => {
      this.dataSource.data = this.reservationStore.$reservations();
      this.dataSource.paginator = this.$paginator();
    });
  }

  titles(reservation: Reservation): string {
    return reservation.details.map(d => d.book?.title).join(', ');
  }

  viewDetails(reservation: Reservation){
    this.dialog.open<SearchDialogComponent, Reservation>(SearchDialogComponent, {
      data: reservation, width: '600px', maxWidth: '95vw'
    });
  }

  delete(id: number){
    this.dialog.open(ConfirmDialogComponent).afterClosed().pipe(
      filter(confirmed => confirmed === true),
      switchMap(() => this.reservationService.delete(id)),
      tap(()=> {
        this.reservationStore.reload();
        this.snackBar.open('Reserva eliminada', 'INFO', { duration: 3000 });
      })
    ).subscribe();
  }
}
