import { computed, inject, Service, signal } from "@angular/core";
import { BookService } from "../services/book.service";
import { httpResource } from "@angular/common/http";
import { Book } from "../model/book";

@Service({ autoProvided: false })
export class BookEditStore{

    private readonly bookService = inject(BookService);
    readonly $id = signal<number | null>(null);

    private readonly $bookRequest = computed( ()=> {
        const id = this.$id();
        return id ? `${this.bookService.resourceUrl}/${id}` : null;
    });

    readonly bookResource = httpResource<Book>(() => this.$bookRequest());

    setId(id: number){
        this.$id.set(id);
    }

}
