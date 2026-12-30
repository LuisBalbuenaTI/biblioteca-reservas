import { computed, inject, Service, signal } from "@angular/core";
import { ClientService } from "../services/client.service";
import { httpResource } from "@angular/common/http";
import { Client } from "../model/client";

@Service({ autoProvided: false })
export class ClientEditStore{

    private readonly clientService = inject(ClientService);
    readonly $id = signal<number | null>(null);

    private readonly $clientRequest = computed( ()=> {
        const id = this.$id();
        return id ? `${this.clientService.resourceUrl}/${id}` : null;
    });

    readonly clientResource = httpResource<Client>(() => this.$clientRequest());

    setId(id: number){
        this.$id.set(id);
    }

}
