import { Component, input } from '@angular/core';
import { RouterModule } from '@angular/router';

import SharedModule from 'app/shared/shared.module';
import { IPhone } from '../phone.model';

@Component({
  selector: 'jhi-phone-detail',
  templateUrl: './phone-detail.component.html',
  imports: [SharedModule, RouterModule],
})
export class PhoneDetailComponent {
  phone = input<IPhone | null>(null);

  previousState(): void {
    window.history.back();
  }
}
