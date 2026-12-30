import { Component, computed, effect, inject } from '@angular/core';
import { FormRoot, FormField } from '@angular/forms/signals';
import { CategoryForm } from '../../forms/category.form';
import { MatInputModule } from '@angular/material/input';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatButtonModule } from '@angular/material/button';
import { MatIconModule } from '@angular/material/icon';
import { MatCheckboxModule } from '@angular/material/checkbox';
import { ActivatedRoute, Router, RouterLink } from '@angular/router';
import { toSignal } from '@angular/core/rxjs-interop';
import { CategoryEditStore } from '../../../store/category-edit.store';
import { Category } from '../../../model/category';
import { CategoryService } from '../../../services/category.service';
import { CategoryStore } from '../../../store/category.store';
import { NotificationService } from '../../../services/notification.service';


@Component({
  imports: [
    FormRoot,
    MatInputModule,
    MatFormFieldModule,
    MatButtonModule,
    MatIconModule,
    MatCheckboxModule,
    FormField,
    RouterLink
  ],
  selector: 'app-category-edit',
  styleUrl: './category-edit.component.css',
  templateUrl: './category-edit.component.html',
  providers: [CategoryForm, CategoryEditStore]
})
export class CategoryEditComponent {

  protected readonly categoryForm = inject(CategoryForm);
  protected readonly categoryEditStore = inject(CategoryEditStore);
  private readonly categoryStore = inject(CategoryStore);
  private readonly categoryService = inject(CategoryService);

  private readonly route = inject(ActivatedRoute);
  private readonly router = inject(Router);
  private readonly notificationService = inject(NotificationService);

  private readonly $params = toSignal(this.route.params, { initialValue: {}});

  protected $id = computed( ()=> {
    const id = this.$params()['id'];
    return id ? Number(id) : null;
  });

  protected $isEdit = computed(()=> this.$id() !== null);

  constructor(){
    effect( ()=> {
      this.categoryEditStore.setId(this.$id());
    });

    effect( ()=> {
      if(this.categoryEditStore.categoryResource.hasValue()){
        this.categoryForm.patch(this.categoryEditStore.categoryResource.value())
      }
    })
  }

  operate(){
    if(this.categoryForm.isInvalid()) return;

    const isEdit = this.$isEdit();
    const id = this.$id();
    const category: Category = this.categoryForm.value();

    const operation$ = isEdit ? this.categoryService.update(id, category) : this.categoryService.save(category);

    operation$.subscribe(()=> {
      this.categoryStore.reload();
      this.notificationService.notify(isEdit ? 'Actualizado' : 'Registrado')
      this.router.navigate(['/pages/category'])
    });
  }
}
