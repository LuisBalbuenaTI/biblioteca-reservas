import { ApplicationConfig, provideBrowserGlobalErrorListeners } from '@angular/core';
import { provideRouter } from '@angular/router';
import { MatPaginatorIntl } from '@angular/material/paginator';
import { MatStepperIntl } from '@angular/material/stepper';
import { EsPaginatorIntl } from './shared/es-paginator-intl';
import { routes } from './app.routes';
import { provideHttpClient, withInterceptors } from '@angular/common/http';
import { serverErrorInterceptor } from './interceptor/server-error.interceptor';

export const appConfig: ApplicationConfig = {
  providers: [
    provideBrowserGlobalErrorListeners(),
    provideRouter(routes),
    { provide: MatPaginatorIntl, useClass: EsPaginatorIntl },
    { provide: MatStepperIntl, useFactory: () => Object.assign(new MatStepperIntl(), { completedLabel: 'Completado', editableLabel: 'Editable' }) },
    provideHttpClient(
      withInterceptors([serverErrorInterceptor])
    )
  ]
};
