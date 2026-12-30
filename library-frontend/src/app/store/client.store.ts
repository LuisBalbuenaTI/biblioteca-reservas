import { httpResource } from "@angular/common/http";
import { Client } from "../model/client";
import { computed, inject, Service, signal } from "@angular/core";
import { ClientService } from "../services/client.service";
import { emptyPageResponse, PageResponse } from "../shared/models/page-response";

@Service({ autoProvided: false})
export class ClientStore{

    private readonly clientService = inject(ClientService);
    readonly $pageRequest = signal({ page: 0, size: 3});

    readonly clientsResource = httpResource<PageResponse<Client>>(
        () => ({
            url: `${this.clientService.resourceUrl}/pageable`,
            params: {
                page: this.$pageRequest().page,
                size: this.$pageRequest().size,
            },
        }),
        {
            defaultValue: emptyPageResponse<Client>(),
        },
    );

    readonly $clients = computed(() => this.clientsResource.value().content);
    readonly $totalElements = computed(() => this.clientsResource.value().page.totalElements);
    readonly $loading = this.clientsResource.isLoading;
    readonly $error = this.clientsResource.error;

    change(page: number, size: number){
        this.$pageRequest.set({ page, size });
    }

    reload(){
        this.clientsResource.reload();
    }
}
