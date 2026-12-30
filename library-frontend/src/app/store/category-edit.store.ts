import { computed, inject, Service, signal } from "@angular/core";
import { CategoryService } from "../services/category.service";
import { httpResource } from "@angular/common/http";
import { Category } from "../model/category";

@Service({ autoProvided: false })
export class CategoryEditStore{

    private readonly categoryService = inject(CategoryService);
    readonly $id = signal<number | null>(null);

    private readonly $categoryRequest = computed( ()=> {
        const id = this.$id();
        return id ? `${this.categoryService.resourceUrl}/${id}` : null;
    });

    readonly categoryResource = httpResource<Category>(() => this.$categoryRequest());

    setId(id: number){
        this.$id.set(id);
    }

}
