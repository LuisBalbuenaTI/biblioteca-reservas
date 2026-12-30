import { Service, signal } from "@angular/core";
import { Client } from "../../model/client";
import { disabled, email, form, max, maxLength, min, minLength, required } from "@angular/forms/signals";

const emptyClient = (): Client => ({
    idClient: null,
    firstName: '',
    lastName: '',
    dni: '',
    address: '',
    phone: '',
    email: ''
});

@Service({ autoProvided: false})
export class ClientForm{

    readonly $model = signal<Client>(emptyClient());

    // Mismas reglas que ClientDTO en el backend
    readonly $form = form(this.$model, (path) => {

        disabled(path.idClient);

        required(path.firstName);
        maxLength(path.firstName, 70);

        required(path.lastName);
        maxLength(path.lastName, 70);

        required(path.dni);
        minLength(path.dni, 8);
        maxLength(path.dni, 8);

        maxLength(path.address, 150);

        required(path.phone);
        minLength(path.phone, 9);
        maxLength(path.phone, 9);

        required(path.email);
        email(path.email);
        maxLength(path.email, 55);
    });

    readonly isInvalid = () => this.$form().invalid();

    patch(client: Client){
        // El backend omite los campos null (JsonInclude NON_NULL), se completan con los valores vacios
        this.$model.set({ ...emptyClient(), ...client, address: client.address ?? '' });
    }

    value(){
        return this.$model();
    }

    reset(){
        this.$model.set(emptyClient());
    }
}
