import { inject, Service } from "@angular/core";
import { ReservationService } from "../services/reservation.service";
import { httpResource } from "@angular/common/http";

@Service({ autoProvided: false})
export class ReportStore {

    private readonly reservationService = inject(ReservationService);

    readonly chartDataResource = httpResource<any[]>( () => this.reservationService.reportUrl, { defaultValue: [] } );

    readonly $chartData = this.chartDataResource.value;

}
