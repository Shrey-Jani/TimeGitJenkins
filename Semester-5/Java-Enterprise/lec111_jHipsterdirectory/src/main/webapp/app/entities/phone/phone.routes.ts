import { Routes } from '@angular/router';

import { UserRouteAccessService } from 'app/core/auth/user-route-access.service';
import { ASC } from 'app/config/navigation.constants';
import PhoneResolve from './route/phone-routing-resolve.service';

const phoneRoute: Routes = [
  {
    path: '',
    loadComponent: () => import('./list/phone.component').then(m => m.PhoneComponent),
    data: {
      defaultSort: `id,${ASC}`,
    },
    canActivate: [UserRouteAccessService],
  },
  {
    path: ':id/view',
    loadComponent: () => import('./detail/phone-detail.component').then(m => m.PhoneDetailComponent),
    resolve: {
      phone: PhoneResolve,
    },
    canActivate: [UserRouteAccessService],
  },
  {
    path: 'new',
    loadComponent: () => import('./update/phone-update.component').then(m => m.PhoneUpdateComponent),
    resolve: {
      phone: PhoneResolve,
    },
    canActivate: [UserRouteAccessService],
  },
  {
    path: ':id/edit',
    loadComponent: () => import('./update/phone-update.component').then(m => m.PhoneUpdateComponent),
    resolve: {
      phone: PhoneResolve,
    },
    canActivate: [UserRouteAccessService],
  },
];

export default phoneRoute;
