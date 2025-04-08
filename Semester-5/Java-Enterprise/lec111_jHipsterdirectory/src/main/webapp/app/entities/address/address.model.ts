import { IStudent } from 'app/entities/student/student.model';

export interface IAddress {
  id: number;
  street?: string | null;
  city?: string | null;
  provinceOrState?: string | null;
  country?: string | null;
  student?: IStudent | null;
}

export type NewAddress = Omit<IAddress, 'id'> & { id: null };
