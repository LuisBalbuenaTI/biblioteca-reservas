import { Component, computed, effect, inject, signal } from '@angular/core';
import { FormRoot, FormField } from '@angular/forms/signals';
import { BookForm } from '../../forms/book.form';
import { MatInputModule } from '@angular/material/input';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatButtonModule } from '@angular/material/button';
import { MatIconModule } from '@angular/material/icon';
import { MatCheckboxModule } from '@angular/material/checkbox';
import { MatSelectModule } from '@angular/material/select';
import { MAT_DIALOG_DATA, MatDialogModule, MatDialogRef } from '@angular/material/dialog';
import { BookEditStore } from '../../../store/book-edit.store';
import { Book } from '../../../model/book';
import { BookService } from '../../../services/book.service';
import { CategoryStore } from '../../../store/category.store';

// Datos que recibe el dialogo: idBook null significa registro nuevo
export interface BookDialogData {
  idBook: number | null;
}

@Component({
  imports: [
    FormRoot,
    MatInputModule,
    MatFormFieldModule,
    MatButtonModule,
    MatIconModule,
    MatCheckboxModule,
    MatSelectModule,
    FormField,
    MatDialogModule
  ],
  selector: 'app-book-edit',
  styleUrl: './book-edit.component.css',
  templateUrl: './book-edit.component.html',
  // CategoryStore alimenta el selector de categorias (usa el CategoryService existente)
  providers: [BookForm, BookEditStore, CategoryStore]
})
export class BookEditComponent {

  protected readonly bookForm = inject(BookForm);
  protected readonly bookEditStore = inject(BookEditStore);
  private readonly bookService = inject(BookService);
  private readonly categoryStore = inject(CategoryStore);
  protected readonly $categories = this.categoryStore.$categories;

  // El dialogo se crea desde el injector raiz: no ve el BookStore del listado,
  // por eso solo se cierra con true y el padre recarga y notifica
  private readonly data = inject<BookDialogData>(MAT_DIALOG_DATA);
  private readonly dialogRef = inject<MatDialogRef<BookEditComponent, boolean>>(MatDialogRef);

  protected $id = signal<number | null>(this.data?.idBook ?? null);

  protected $isEdit = computed(()=> this.$id() !== null);

  constructor(){
    effect( ()=> {
      this.bookEditStore.setId(this.$id());
    });

    // Cuando llega el libro desde el backend, se carga en el formulario
    effect( ()=> {
      if(this.bookEditStore.bookResource.hasValue()){
        this.bookForm.patch(this.bookEditStore.bookResource.value());
      }
    });
  }

  operate(){
    if(this.bookForm.isInvalid()) return;

    const isEdit = this.$isEdit();
    const id = this.$id();
    const book: Book = this.bookForm.value();

    const operation$ = isEdit ? this.bookService.update(id, book) : this.bookService.save(book);

    operation$.subscribe(()=> {
      this.dialogRef.close(true);
    });
  }
}
