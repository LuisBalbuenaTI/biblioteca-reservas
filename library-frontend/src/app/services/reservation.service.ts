import { HttpParams, HttpResourceRequest } from '@angular/common/http';
import { Service } from '@angular/core';
import { environment } from '../../environments/environment.development';
import { Reservation } from '../model/reservation';
import { FilterReservationDTO } from '../model/filter-reservation-dto';
import { GenericService } from './generic.service';

@Service()
export class ReservationService extends GenericService<Reservation>{

    protected override url: string = `${environment.HOST}/v1/reservations`;
    readonly reportUrl = `${this.url}/countByDate`;

    // Busqueda por datos del cliente: POST con cuerpo (httpResource no puede expresar un POST)
    searchByOthers(dto: FilterReservationDTO){
        return this.http.post<Reservation[]>(`${this.url}/search/others`, dto);
    }

    // Busqueda por fechas: GET con query params (yyyy-MM-ddTHH:mm:ss).
    // Devuelve la descripcion de la peticion para que la consuma httpResource en SearchStore
    searchDates(date1: string, date2: string): HttpResourceRequest{
        const params = new HttpParams()
            .set('date1', date1)
            .set('date2', date2);

        return { url: `${this.url}/search/dates`, params };
    }
}
