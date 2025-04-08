import { IPhone, NewPhone } from './phone.model';

export const sampleWithRequiredData: IPhone = {
  id: 27656,
};

export const sampleWithPartialData: IPhone = {
  id: 20100,
  phone: '753-280-5659 x34637',
};

export const sampleWithFullData: IPhone = {
  id: 18260,
  phone: '(971) 418-3746 x21482',
};

export const sampleWithNewData: NewPhone = {
  id: null,
};

Object.freeze(sampleWithNewData);
Object.freeze(sampleWithRequiredData);
Object.freeze(sampleWithPartialData);
Object.freeze(sampleWithFullData);
