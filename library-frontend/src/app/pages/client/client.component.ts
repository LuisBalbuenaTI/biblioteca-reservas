import { Component, effect, inject, viewChild } from '@angular/core';
import { ClientService } from '../../services/client.service';
import { Client } from '../../model/client';
import { ClientStore } from '../../store/client.store';
import { MatTableDataSource, MatTableModule } from '@angular/material/table';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatInputModule } from '@angular/material/input';
import { MatButtonModule } from '@angular/material/button';
import { MatPaginator, MatPaginatorModule, PageEvent } from '@angular/material/paginator';
import { MatSort, MatSortModule } from '@angular/material/sort';
import { MatIconModule } from '@angular/material/icon';
import { RouterLink, RouterOutlet } from '@angular/router';
import { NotificationService } from '../../services/notification.service';
import { MatSnackBar, MatSnackBarModule } from '@angular/material/snack-bar';
import { MatDialog } from '@angular/material/dialog';
import { ConfirmDialogComponent } from '../../shared/components/confirm-dialog/confirm-dialog.component';
import { filter, switchMap, tap } from 'rxjs';

@Component({
  imports: [
    MatTableModule,
    MatFormFieldModule,
    MatInputModule,
    MatButtonModule,
    MatPaginatorModule,
    MatSortModule,
    MatIconModule,
    RouterOutlet,
    RouterLink,
    MatSnackBarModule
  ],
  providers: [ClientStore],
  selector: 'app-client',
  styleUrl: './client.component.css',
  templateUrl: './client.component.html',
})
export class ClientComponent {

  private readonly clientService = inject(ClientService);
  private readonly clientStore = inject(ClientStore);
  private readonly notificationService = inject(NotificationService);
  protected $clients = this.clientStore.$clients;

  protected readonly dataSource = new MatTableDataSource<Client>();
  protected displayedColumns: string[] = ['idClient', 'firstName', 'lastName', 'dni', 'phone', 'email', 'actions'];
  protected readonly $sort = viewChild(MatSort);
  private readonly snackBar = inject(MatSnackBar);
  private readonly dialog = inject(MatDialog);

  protected $pageRequest = this.clientStore.$pageRequest;
  protected $totalElements = this.clientStore.$totalElements;

  constructor() {
    this.setupTableEffect();
    this.setupNotificationEffect();
  }

  private setupTableEffect() {
    effect(() => {
      const data = this.$clients();
      //const p = this.$paginator();
      const s = this.$sort();

      this.dataSource.data = data;
      //this.dataSource.paginator = p;
      this.dataSource.sort = s;
    });
  }

  private setupNotificationEffect(){
    effect(() => {
      const message = this.notificationService.$message();
      if(message){
        this.snackBar.open(message, 'INFO', { duration: 3000, horizontalPosition: 'left', verticalPosition: 'top' });
        this.notificationService.clear();
      }
    });
  }

  delete(id: number){
    this.dialog.open(ConfirmDialogComponent).afterClosed().pipe(
      filter(confirmed => confirmed === true),
      switchMap(() => this.clientService.delete(id)),
      tap(()=> {
        this.clientStore.reload();
        this.notificationService.notify('Eliminado');
      })
    ).subscribe();
  }

  applyFilter(e: Event){
    const filterValue = (e.target as HTMLInputElement).value;
    this.dataSource.filter = filterValue.trim().toLowerCase();
  }

  changePage(e: PageEvent){
    this.clientStore.change(e.pageIndex, e.pageSize);
  }
}
