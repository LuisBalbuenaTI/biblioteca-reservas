import { Component, computed, ElementRef, inject, signal, viewChild } from '@angular/core';
import { DatePipe, formatDate } from '@angular/common';
import { FormField } from '@angular/forms/signals';
import { MatStepper, MatStepperModule } from '@angular/material/stepper';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatInputModule } from '@angular/material/input';
import { MatSelectModule } from '@angular/material/select';
import { MatDatepickerModule } from '@angular/material/datepicker';
import { provideEsDateAdapter } from '../../shared/es-date-adapter';
import { MatButtonModule } from '@angular/material/button';
import { MatIconModule } from '@angular/material/icon';
import { MatAutocompleteModule, MatAutocompleteSelectedEvent } from '@angular/material/autocomplete';
import { MatListModule } from '@angular/material/list';
import { MatSnackBar, MatSnackBarModule } from '@angular/material/snack-bar';
import { ReservationWizardForm } from '../forms/reservation-wizard.form';
import { ReservationWizardStore } from '../../store/reservation-wizard.store';
import { ReservationService } from '../../services/reservation.service';
import { Reservation } from '../../model/reservation';
import { Book } from '../../model/book';

@Component({
  imports: [
    FormField,
    DatePipe,
    MatStepperModule,
    MatFormFieldModule,
    MatInputModule,
    MatSelectModule,
    MatDatepickerModule,
    MatButtonModule,
    MatIconModule,
    MatAutocompleteModule,
    MatListModule,
    MatSnackBarModule
  ],
  selector: 'app-reservation-wizard',
  styleUrl: './reservation-wizard.component.css',
  templateUrl: './reservation-wizard.component.html',
  providers: [ReservationWizardForm, ReservationWizardStore, provideEsDateAdapter()]
})
export class ReservationWizardComponent {

  protected readonly wizardForm = inject(ReservationWizardForm);
  private readonly wizardStore = inject(ReservationWizardStore);
  private readonly reservationService = inject(ReservationService);
  private readonly snackBar = inject(MatSnackBar);

  protected readonly $clients = this.wizardStore.$clients;
  private readonly $books = this.wizardStore.$books;

  protected readonly $stepper = viewChild(MatStepper);
  private readonly $bookInput = viewChild<ElementRef<HTMLInputElement>>('bookInput');

  // No se permiten reservas en fechas pasadas
  protected readonly minDate = new Date();

  // Estado del wizard que no vive en el formulario
  protected readonly $selectedBooks = signal<Book[]>([]);

  // Autocomplete de libros: texto escrito y libro elegido (aun no agregado)
  protected readonly $bookFilter = signal('');
  protected readonly $bookCandidate = signal<Book | null>(null);

  // Solo libros disponibles, y oculta los ya agregados: el mismo libro no puede ir dos veces en la reserva
  protected readonly $filteredBooks = computed(() => {
    const text = this.$bookFilter().trim().toLowerCase();
    const selectedIds = new Set(this.$selectedBooks().map(b => b.idBook));
    return this.$books()
      .filter(b => b.available && !selectedIds.has(b.idBook))
      .filter(b => !text || b.title?.toLowerCase().includes(text) || b.author?.toLowerCase().includes(text));
  });

  protected readonly $selectedClient = computed(() => {
    const id = this.wizardForm.$model().idClient;
    return this.$clients().find(c => c.idClient === id) ?? null;
  });

  // Paso 1 completo: cliente, fecha y al menos un libro
  protected readonly $step1Completed = computed(() =>
    this.wizardForm.isHeaderValid() && this.$selectedBooks().length > 0
  );

  protected readonly displayBook = (book: Book | string | null): string =>
    typeof book === 'string' ? book : book?.title ?? '';

  onBookInput(e: Event){
    this.$bookFilter.set((e.target as HTMLInputElement).value);
    this.$bookCandidate.set(null);
  }

  onBookSelected(e: MatAutocompleteSelectedEvent){
    this.$bookCandidate.set(e.option.value as Book);
  }

  addBook(){
    const book = this.$bookCandidate();
    if(!book) return;

    // Segunda defensa contra duplicados, ademas del filtro del autocomplete
    if(this.$selectedBooks().some(b => b.idBook === book.idBook)) return;

    this.$selectedBooks.update(list => [...list, book]);
    this.clearBookInput();
  }

  removeBook(idBook: number){
    this.$selectedBooks.update(list => list.filter(b => b.idBook !== idBook));
  }

  save(){
    // Misma condicion que deshabilita el boton: nunca se envia una reserva incompleta
    if(!this.$step1Completed()) return;

    const { reservationDate } = this.wizardForm.value();

    const reservation: Reservation = {
      client: this.$selectedClient(),
      reservationDate: this.toLocalDateTime(reservationDate),
      details: this.$selectedBooks().map(book => ({ book }))
    };

    // Una sola peticion (y una sola transaccion en el backend): reserva + detalles
    this.reservationService.save(reservation).subscribe(() => {
      this.snackBar.open('Reserva registrada', 'INFO', { duration: 2000 });
      this.cleanControls();
    });
  }

  // LocalDateTime sin zona horaria: toISOString() agregaria 'Z' y desplazaria la hora a UTC
  private toLocalDateTime(date: Date): string {
    return formatDate(date, "yyyy-MM-dd'T'HH:mm:ss", 'en-US');
  }

  private clearBookInput(){
    this.$bookFilter.set('');
    this.$bookCandidate.set(null);
    const input = this.$bookInput()?.nativeElement;
    if(input) input.value = '';
  }

  private cleanControls(){
    this.wizardForm.reset();
    this.$selectedBooks.set([]);
    this.clearBookInput();
    this.$stepper()?.reset();
  }
}
