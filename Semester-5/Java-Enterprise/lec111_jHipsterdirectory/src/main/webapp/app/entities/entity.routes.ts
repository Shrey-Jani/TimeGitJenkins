import { Routes } from '@angular/router';

const routes: Routes = [
  {
    path: 'authority',
    data: { pageTitle: 'lec111JHipsterdirectoryApp.adminAuthority.home.title' },
    loadChildren: () => import('./admin/authority/authority.routes'),
  },
  {
    path: 'student',
    data: { pageTitle: 'lec111JHipsterdirectoryApp.student.home.title' },
    loadChildren: () => import('./student/student.routes'),
  },
  {
    path: 'address',
    data: { pageTitle: 'lec111JHipsterdirectoryApp.address.home.title' },
    loadChildren: () => import('./address/address.routes'),
  },
  {
    path: 'phone',
    data: { pageTitle: 'lec111JHipsterdirectoryApp.phone.home.title' },
    loadChildren: () => import('./phone/phone.routes'),
  },
  /* jhipster-needle-add-entity-route - JHipster will add entity modules routes here */
];

export default routes;
