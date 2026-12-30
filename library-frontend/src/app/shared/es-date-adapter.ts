import { Injectable, Provider } from '@angular/core';
import { DateAdapter, MAT_DATE_LOCALE, NativeDateAdapter, provideNativeDateAdapter } from '@angular/material/core';

// El adaptador nativo lee las fechas escritas a mano como MM/DD/YYYY; aqui se leen como DD/MM/YYYY
@Injectable()
export class EsDateAdapter extends NativeDateAdapter {

  override parse(value: any): Date | null {
    if (typeof value !== 'string' || !value.trim()) return super.parse(value);

    const match = value.trim().match(/^(\d{1,2})\/(\d{1,2})\/(\d{4})$/);
    if (!match) return this.invalid();

    const [day, month, year] = [Number(match[1]), Number(match[2]), Number(match[3])];
    const date = new Date(year, month - 1, day);
    // 31/02 no debe convertirse en 03/03
    return date.getMonth() === month - 1 && date.getDate() === day ? date : this.invalid();
  }

  override getFirstDayOfWeek(): number {
    return 1;
  }
}

export const provideEsDateAdapter = (): Provider[] => [
  provideNativeDateAdapter(),
  { provide: MAT_DATE_LOCALE, useValue: 'es-PE' },
  { provide: DateAdapter, useClass: EsDateAdapter }
];
