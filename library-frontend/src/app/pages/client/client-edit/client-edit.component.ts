import { Component, computed, effect, inject } from '@angular/core';
import { FormRoot, FormField } from '@angular/forms/signals';
import { ClientForm } from '../../forms/client.form';
import { MatInputModule } from '@angular/material/input';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatButtonModule } from '@angular/material/button';
import { MatIconModule } from '@angular/material/icon';
import { ActivatedRoute, Router, RouterLink } from '@angular/router';
import { toSignal } from '@angular/core/rxjs-interop';
import { ClientEditStore } from '../../../store/client-edit.store';
import { Client } from '../../../model/client';
import { ClientService } from '../../../services/client.service';
import { ClientStore } from '../../../store/client.store';
import { NotificationService } from '../../../services/notification.service';


@Component({
  imports: [
    FormRoot,
    MatInputModule,
    MatFormFieldModule,
    MatButtonModule,
    MatIconModule,
    FormField,
    RouterLink
  ],
  selector: 'app-client-edit',
  styleUrl: './client-edit.component.css',
  templateUrl: './client-edit.component.html',
  providers: [ClientForm, ClientEditStore]
})
export class ClientEditComponent {

  protected readonly clientForm = inject(ClientForm);
  protected readonly clientEditStore = inject(ClientEditStore);
  private readonly clientStore = inject(ClientStore);
  private readonly clientService = inject(ClientService);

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
      this.clientEditStore.setId(this.$id());
    });

    effect( ()=> {
      if(this.clientEditStore.clientResource.hasValue()){
        this.clientForm.patch(this.clientEditStore.clientResource.value())
      }
    })
  }

  operate(){
    if(this.clientForm.isInvalid()) return;

    const isEdit = this.$isEdit();
    const id = this.$id();
    const client: Client = this.clientForm.value();

    const operation$ = isEdit ? this.clientService.update(id, client) : this.clientService.save(client);

    operation$.subscribe(()=> {
      this.clientStore.reload();
      this.notificationService.notify(isEdit ? 'Actualizado' : 'Registrado')
      this.router.navigate(['/pages/client'])
    });
  }
}
