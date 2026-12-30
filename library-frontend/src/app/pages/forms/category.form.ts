import { Service, signal } from "@angular/core";
import { Category } from "../../model/category";
import { disabled, email, form, max, maxLength, min, minLength, required } from "@angular/forms/signals";

const emptyCategory = (): Category => ({
    idCategory: null,
    name: '',
    description: '',
    enabled: true
});

@Service({ autoProvided: false})
export class CategoryForm{

    readonly $model = signal<Category>(emptyCategory());

    // Mismas reglas que CategoryDTO en el backend
    readonly $form = form(this.$model, (path) => {

        disabled(path.idCategory);

        required(path.name);
        minLength(path.name, 3);
        maxLength(path.name, 50);

        maxLength(path.description, 150);
    });

    readonly isInvalid = () => this.$form().invalid();

    patch(category: Category){
        // El backend omite los campos null (JsonInclude NON_NULL), se completan con los valores vacios
        this.$model.set({ ...emptyCategory(), ...category, description: category.description ?? '' });
    }

    value(){
        return this.$model();
    }

    reset(){
        this.$model.set(emptyCategory());
    }
}
