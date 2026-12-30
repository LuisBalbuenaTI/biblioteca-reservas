import { HttpInterceptorFn, HttpResponse } from "@angular/common/http";
import { inject } from "@angular/core";
import { MatSnackBar } from "@angular/material/snack-bar";
import { environment } from "../../environments/environment.development";
import { catchError, EMPTY, retry, tap } from "rxjs";

export const serverErrorInterceptor: HttpInterceptorFn = (req, next) => {

    const snackBar = inject(MatSnackBar);

    const retryCount = req.method === 'GET' ? environment.RETRY : 0;

     return next(req).pipe(
        tap(event => {
            const body =
                event instanceof HttpResponse
                ? (event.body as { error?: boolean; errorMessage?: string })
                : null;
            if (body?.error === true && body.errorMessage) {
                throw new Error(body.errorMessage);
            }
        }),
        retry({ count: retryCount, delay: 1000}),
        catchError(err => {
            // El backend responde con CustomErrorTemplate { datetime, message, details }
            const message = err.error?.message ?? err.message;

            if (err.status === 400) {
                snackBar.open(message, 'ERROR 400', { duration: 5000 });
            } else if (err.status === 404) {
                snackBar.open('No existe el recurso', 'ERROR 404', { duration: 5000 });
            } else if (err.status === 409) {
                snackBar.open('El registro ya existe o está en uso por otro registro', 'ERROR 409', { duration: 5000 });
            } else if (err.status === 500) {
                snackBar.open(message, 'ERROR 500', { duration: 5000 });
            } else {
                snackBar.open(message, 'ERROR', { duration: 5000 });
            }

            return EMPTY;
        })
    );
}
