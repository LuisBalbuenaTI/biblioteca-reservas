import { Routes } from "@angular/router";
import { CategoryComponent } from "./category/category.component";
import { CategoryEditComponent } from "./category/category-edit/category-edit.component";
import { ClientComponent } from "./client/client.component";
import { ClientEditComponent } from "./client/client-edit/client-edit.component";
import { BookComponent } from "./book/book.component";
import { ReservationWizardComponent } from "./reservation-wizard/reservation-wizard.component";
import { ReservationComponent } from "./reservation/reservation.component";
import { SearchComponent } from "./search/search.component";
import { ReportComponent } from "./report/report.component";

export const pagesRoutes: Routes = [
    { path: 'category', component: CategoryComponent, children: [
        { path: 'new', component: CategoryEditComponent},
        { path: 'edit/:id', component: CategoryEditComponent},
    ]},

    { path: 'client', component: ClientComponent, children: [
        { path: 'new', component: ClientEditComponent},
        { path: 'edit/:id', component: ClientEditComponent},
    ]},

    // El formulario de libro se abre en un MatDialog, sin rutas hijas
    { path: 'book', component: BookComponent },

    // Listado de todas las reservas realizadas
    { path: 'reservation', component: ReservationComponent },

    // Wizard de registro de reserva (solo creacion)
    { path: 'reservation-wizard', component: ReservationWizardComponent },

    // Busqueda de reservas por datos del cliente o por rango de fechas; el detalle se abre en un MatDialog
    { path: 'search', component: SearchComponent },

    { path: 'report', component: ReportComponent }
];
