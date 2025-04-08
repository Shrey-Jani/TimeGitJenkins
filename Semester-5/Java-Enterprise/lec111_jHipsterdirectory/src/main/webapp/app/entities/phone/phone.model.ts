import { IStudent } from 'app/entities/student/student.model';

export interface IPhone {
  id: number;
  phone?: string | null;
  student?: IStudent | null;
}

export type NewPhone = Omit<IPhone, 'id'> & { id: null };
