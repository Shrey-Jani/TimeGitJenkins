import { IAddress, NewAddress } from './address.model';

export const sampleWithRequiredData: IAddress = {
  id: 2568,
};

export const sampleWithPartialData: IAddress = {
  id: 2411,
  street: 'State Road',
};

export const sampleWithFullData: IAddress = {
  id: 16440,
  street: 'Cummings Forge',
  city: 'Miramar',
  provinceOrState: 'huzzah',
  country: 'Micronesia',
};

export const sampleWithNewData: NewAddress = {
  id: null,
};

Object.freeze(sampleWithNewData);
Object.freeze(sampleWithRequiredData);
Object.freeze(sampleWithPartialData);
Object.freeze(sampleWithFullData);
