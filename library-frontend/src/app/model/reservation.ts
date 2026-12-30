import { Client } from "./client";
import { ReservationDetail } from "./reservation-detail";

export class Reservation{
    idReservation?: number;
    client: Client;
    // LocalDateTime del backend: 'YYYY-MM-DDTHH:mm:ss' sin zona horaria
    reservationDate: string;
    details: ReservationDetail[];
}
