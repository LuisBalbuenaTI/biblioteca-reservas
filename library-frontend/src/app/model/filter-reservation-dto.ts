// Cuerpo del POST /v1/reservations/search/others
export class FilterReservationDTO{

    constructor(
        public dni: string | null,
        public fullname: string | null
    ){}
}
