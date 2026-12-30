import { Service, signal } from "@angular/core";
import { form, required } from "@angular/forms/signals";

// Cabecera del wizard: cliente y fecha. La lista de libros la maneja el componente
export interface ReservationWizardModel {
    idClient: number | null;
    reservationDate: Date | null;
}

const emptyReservationWizard = (): ReservationWizardModel => ({
    idClient: null,
    reservationDate: null
});

@Service({ autoProvided: false})
export class ReservationWizardForm{

    readonly $model = signal<ReservationWizardModel>(emptyReservationWizard());

    readonly $form = form(this.$model, (path) => {
        required(path.idClient);
        required(path.reservationDate);
    });

    // Cabecera completa: cliente y fecha presentes
    readonly isHeaderValid = () => this.$form.idClient().valid() && this.$form.reservationDate().valid();

    value(){
        return this.$model();
    }

    reset(){
        this.$model.set(emptyReservationWizard());
        this.$form().reset();
    }
}
