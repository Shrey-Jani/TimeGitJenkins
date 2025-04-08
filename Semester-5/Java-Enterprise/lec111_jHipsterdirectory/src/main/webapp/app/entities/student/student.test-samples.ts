import dayjs from 'dayjs/esm';

import { IStudent, NewStudent } from './student.model';

export const sampleWithRequiredData: IStudent = {
  id: 15380,
};

export const sampleWithPartialData: IStudent = {
  id: 11252,
  name: 'lest till',
  birthday: dayjs('2025-03-27'),
};

export const sampleWithFullData: IStudent = {
  id: 6617,
  name: 'pleasant plain petty',
  email: 'Malcolm.Hahn@gmail.com',
  birthday: dayjs('2025-03-27'),
};

export const sampleWithNewData: NewStudent = {
  id: null,
};

Object.freeze(sampleWithNewData);
Object.freeze(sampleWithRequiredData);
Object.freeze(sampleWithPartialData);
Object.freeze(sampleWithFullData);
