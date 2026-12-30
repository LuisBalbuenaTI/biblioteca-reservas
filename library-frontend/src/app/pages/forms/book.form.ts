import { Service, signal } from "@angular/core";
import { Book } from "../../model/book";
import { disabled, email, form, max, maxLength, min, minLength, required } from "@angular/forms/signals";

const emptyBook = (): Book => ({
    idBook: null,
    idCategory: null,
    title: '',
    author: '',
    isbn: '',
    publicationYear: null,
    available: true
});

@Service({ autoProvided: false})
export class BookForm{

    readonly $model = signal<Book>(emptyBook());

    // Mismas reglas que BookDTO en el backend
    readonly $form = form(this.$model, (path) => {

        disabled(path.idBook);

        required(path.idCategory);

        required(path.title);
        maxLength(path.title, 150);

        required(path.author);
        maxLength(path.author, 100);

        required(path.isbn);
        minLength(path.isbn, 10);
        maxLength(path.isbn, 20);

        required(path.publicationYear);
        min(path.publicationYear, 1000);
        max(path.publicationYear, 2100);
    });

    readonly isInvalid = () => this.$form().invalid();

    patch(book: Book){
        // El backend omite los campos null (JsonInclude NON_NULL), se completan con los valores vacios
        this.$model.set({ ...emptyBook(), ...book });
    }

    value(){
        return this.$model();
    }

    reset(){
        this.$model.set(emptyBook());
    }
}
