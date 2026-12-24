import { AuthService } from '@app/auth/services/auth.service';
import { MockAuthState, mockAuthService } from '@app/recipe/spec/mock.recipe.components';
import { UiModule } from '@app/common/ui/ui.module';
import { ChangePasswordComponent } from '@app/user/components/change-password/change-password.component';
import { UserPassword } from '@app/user/model';
import { UserService } from '@app/user/services/user.service';
import { UserState } from '@app/user/state/user.state';
import { fireEvent, render, RenderResult } from '@testing-library/angular';
import { RxReactiveFormsModule } from '@rxweb/reactive-form-validators';
import { NgxsModule } from '@ngxs/store';
import { NzMessageService } from 'ng-zorro-antd/message';
import { en_US, NZ_I18N } from 'ng-zorro-antd/i18n';
import { of } from 'rxjs';
import { ReactiveFormsModule } from '@angular/forms';
import { NgStringPipesModule } from 'ngx-pipes';

describe('ChangePasswordComponent', () => {
  let component: RenderResult<ChangePasswordComponent>;
  let instance: ChangePasswordComponent;
  let userService: jasmine.SpyObj<UserService>;
  let messageService: jasmine.SpyObj<NzMessageService>;

  beforeEach(async () => {
    userService = jasmine.createSpyObj<UserService>('UserService', ['updatePassword']);
    userService.updatePassword.and.callFake((password: UserPassword) => of(password));
    messageService = jasmine.createSpyObj<NzMessageService>('NzMessageService', ['success', 'error']);

    component = await render(ChangePasswordComponent, {
      imports: [
        NgxsModule.forRoot([MockAuthState, UserState]),
        UiModule,
        ReactiveFormsModule,
        RxReactiveFormsModule,
        NgStringPipesModule
      ],
      providers: [
        { provide: UserService, useValue: userService },
        { provide: AuthService, useValue: mockAuthService },
        { provide: NzMessageService, useValue: messageService },
        { provide: NZ_I18N, useValue: en_US }
      ]
    });

    instance = component.fixture.componentInstance;
  });

  it('should update the password when valid details are submitted', async () => {
    const password: UserPassword = {
      currentPassword: 'current123',
      newPassword: 'newpassword123',
      confirmPassword: 'newpassword123'
    };
    instance.form.setValue(password);
    instance.form.markAsDirty();
    component.fixture.detectChanges();

    expect(instance.form.valid).toBeTrue();
    await fireEvent.click(component.getByRole('button', { name: 'Update Password' }));

    expect(userService.updatePassword).toHaveBeenCalledWith(password);
    expect(messageService.success).toHaveBeenCalledWith('Your password has been successfully updated');
  });

  it('should clear the password fields when reset', async () => {
    instance.form.setValue({
      currentPassword: 'current123',
      newPassword: 'newpassword123',
      confirmPassword: 'newpassword123'
    });
    instance.form.markAsDirty();
    component.fixture.detectChanges();

    await fireEvent.click(component.getByRole('button', { name: 'Reset' }));

    expect(instance.form.pristine).toBeTrue();
    expect(instance.form.value).toEqual({
      currentPassword: null,
      newPassword: null,
      confirmPassword: null
    });
  });

  it('should reject passwords that do not match their confirmation', () => {
    instance.form.setValue({
      currentPassword: 'current123',
      newPassword: 'newpassword123',
      confirmPassword: 'different123'
    });
    instance.form.markAsDirty();
    instance.update();

    expect(instance.form.invalid).toBeTrue();
    expect(userService.updatePassword).not.toHaveBeenCalled();
  });
});
