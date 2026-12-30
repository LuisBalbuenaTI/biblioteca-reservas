import { Component, effect, inject, viewChild } from '@angular/core';
import { BookService } from '../../services/book.service';
import { Book } from '../../model/book';
import { BookStore } from '../../store/book.store';
import { MatTableDataSource, MatTableModule } from '@angular/material/table';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatInputModule } from '@angular/material/input';
import { MatButtonModule } from '@angular/material/button';
import { MatPaginator, MatPaginatorModule } from '@angular/material/paginator';
import { MatSort, MatSortModule } from '@angular/material/sort';
import { MatIconModule } from '@angular/material/icon';
import { NotificationService } from '../../services/notification.service';
import { MatSnackBar, MatSnackBarModule } from '@angular/material/snack-bar';
import { MatDialog } from '@angular/material/dialog';
import { ConfirmDialogComponent } from '../../shared/components/confirm-dialog/confirm-dialog.component';
import { filter, switchMap, tap } from 'rxjs';
import { BookDialogData, BookEditComponent } from './book-edit/book-edit.component';

@Component({
  imports: [
    MatTableModule,
    MatFormFieldModule,
    MatInputModule,
    MatButtonModule,
    MatPaginatorModule,
    MatSortModule,
    MatIconModule,
    MatSnackBarModule
  ],
  providers: [BookStore],
  selector: 'app-book',
  styleUrl: './book.component.css',
  templateUrl: './book.component.html',
})
export class BookComponent {

  private readonly bookService = inject(BookService);
  private readonly bookStore = inject(BookStore);
  private readonly notificationService = inject(NotificationService);
  protected $books = this.bookStore.$books;

  protected readonly dataSource = new MatTableDataSource<Book>();
  protected displayedColumns: string[] = ['idBook', 'title', 'author', 'isbn', 'publicationYear', 'categoryName', 'available', 'actions'];
  protected readonly $sort = viewChild(MatSort);
  private readonly snackBar = inject(MatSnackBar);
  private readonly dialog = inject(MatDialog);

  protected readonly $paginator = viewChild(MatPaginator);

  constructor() {
    this.setupTableEffect();
    this.setupNotificationEffect();
  }

  private setupTableEffect() {
    effect(() => {
      const data = this.$books();
      const p = this.$paginator();
      const s = this.$sort();

      this.dataSource.data = data;
      this.dataSource.paginator = p;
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

  // Abre el formulario en un dialogo (idBook null = nuevo); al guardar, el listado recarga y notifica
  openDialog(idBook: number | null = null){
    this.dialog.open<BookEditComponent, BookDialogData, boolean>(BookEditComponent, {
      data: { idBook }, width: '520px', maxWidth: '95vw'
    }).afterClosed().pipe(
      filter(saved => saved === true),
      tap(() => {
        this.bookStore.reload();
        this.notificationService.notify(idBook ? 'Actualizado' : 'Registrado');
      })
    ).subscribe();
  }

  delete(id: number){
    this.dialog.open(ConfirmDialogComponent).afterClosed().pipe(
      filter(confirmed => confirmed === true),
      switchMap(() => this.bookService.delete(id)),
      tap(()=> {
        this.bookStore.reload();
        this.notificationService.notify('Eliminado');
      })
    ).subscribe();
  }

  applyFilter(e: Event){
    const filterValue = (e.target as HTMLInputElement).value;
    this.dataSource.filter = filterValue.trim().toLowerCase();
  }
}
