import { AuthService } from '@app/auth/services/auth.service';
import { mockAuthService } from '@app/recipe/spec/mock.recipe.components';
import { UiModule } from '@app/common/ui/ui.module';
import { RegisterComponent } from '@app/user/components/register/register.component';
import { UserService } from '@app/user/services/user.service';
import { UserState } from '@app/user/state/user.state';
import { fireEvent, render, RenderResult } from '@testing-library/angular';
import { RxReactiveFormsModule } from '@rxweb/reactive-form-validators';
import { NgxsModule } from '@ngxs/store';
import { NzMessageService } from 'ng-zorro-antd/message';
import { en_US, NZ_I18N } from 'ng-zorro-antd/i18n';
import { of } from 'rxjs';
import { Router } from '@angular/router';
import { RouterTestingModule } from '@angular/router/testing';
import { ReactiveFormsModule } from '@angular/forms';
import { TestBed } from '@angular/core/testing';

describe('RegisterComponent', () => {
  let component: RenderResult<RegisterComponent>;
  let instance: RegisterComponent;
  let userService: jasmine.SpyObj<UserService>;
  let messageService: jasmine.SpyObj<NzMessageService>;

  beforeEach(async () => {
    userService = jasmine.createSpyObj<UserService>('UserService', ['signUp']);
    userService.signUp.and.returnValue(of('registered'));
    messageService = jasmine.createSpyObj<NzMessageService>('NzMessageService', ['success', 'error']);

    component = await render(RegisterComponent, {
      imports: [
        NgxsModule.forRoot([UserState]),
        UiModule,
        ReactiveFormsModule,
        RxReactiveFormsModule,
        RouterTestingModule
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

  it('should keep registration disabled until all fields are valid', () => {
    expect((component.getByRole('button', { name: 'Register' }) as HTMLButtonElement).disabled).toBeTrue();
  });

  it('should submit a valid registration and navigate to login', async () => {
    const router = TestBed.inject(Router);
    const navigateSpy = spyOn(router, 'navigate').and.returnValue(Promise.resolve(true));
    instance.form.patchValue({
      firstName: 'Taylor',
      surname: 'Brewster',
      username: 'taylorb',
      email: 'taylor@example.com',
      password: 'secret123',
      confirm: 'secret123'
    });
    instance.form.markAsDirty();
    component.fixture.detectChanges();

    expect((component.getByRole('button', { name: 'Register' }) as HTMLButtonElement).disabled).toBeFalse();
    await fireEvent.click(component.getByRole('button', { name: 'Register' }));
    await component.fixture.whenStable();

    expect(userService.signUp).toHaveBeenCalledWith(jasmine.objectContaining({
      firstName: 'Taylor',
      surname: 'Brewster',
      username: 'taylorb',
      email: 'taylor@example.com',
      password: 'secret123',
      confirm: 'secret123',
      roles: ['user']
    }));
    expect(messageService.success).toHaveBeenCalledWith('Your account has been registered and you can now login !');
    expect(navigateSpy).toHaveBeenCalledWith(['/welcome/login']);
  });
});
