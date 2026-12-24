import { ComponentFixture } from '@angular/core/testing';
import { ReactiveFormsModule } from '@angular/forms';
import { AuthService } from '@app/auth/services/auth.service';
import { MockAuthState, mockAuthService } from '@app/recipe/spec/mock.recipe.components';
import { UiModule } from '@app/common/ui/ui.module';
import { UserDetails } from '@app/user/model';
import { EditRegistrationComponent } from '@app/user/components/edit-registration/edit-registration.component';
import { UserService } from '@app/user/services/user.service';
import { UserState, UserStateModel } from '@app/user/state/user.state';
import { fireEvent, render, RenderResult } from '@testing-library/angular';
import { RxReactiveFormsModule } from '@rxweb/reactive-form-validators';
import { NgxsModule, State } from '@ngxs/store';
import { Injectable } from '@angular/core';
import { NgStringPipesModule } from 'ngx-pipes';
import { NzMessageService } from 'ng-zorro-antd/message';
import { en_US, NZ_I18N } from 'ng-zorro-antd/i18n';
import { of } from 'rxjs';

const mockUserDetails: UserDetails = {
  id: 1,
  firstName: 'Taylor',
  surname: 'Brewster',
  email: 'taylor@example.com'
};

@State<UserStateModel>({
  name: 'user',
  defaults: {
    userDetails: mockUserDetails,
    savingUser: false
  }
})
@Injectable()
class MockUserState extends UserState {}

describe('EditRegistrationComponent', () => {
  let component: RenderResult<EditRegistrationComponent>;
  let fixture: ComponentFixture<EditRegistrationComponent>;
  let instance: EditRegistrationComponent;
  let userService: jasmine.SpyObj<UserService>;
  let messageService: jasmine.SpyObj<NzMessageService>;

  beforeEach(async () => {
    userService = jasmine.createSpyObj<UserService>('UserService', ['updateUserDetails']);
    userService.updateUserDetails.and.returnValue(of(mockUserDetails));
    messageService = jasmine.createSpyObj<NzMessageService>('NzMessageService', ['success']);

    component = await render(EditRegistrationComponent, {
      imports: [
        NgxsModule.forRoot([MockUserState, MockAuthState]),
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

    fixture = component.fixture;
    instance = fixture.componentInstance;
  });

  it('should populate the registration form and disable actions when pristine', () => {
    expect((component.getByRole('textbox', { name: 'First Name' }) as HTMLInputElement).value).toBe('Taylor');
    expect((component.getByRole('textbox', { name: 'Surname' }) as HTMLInputElement).value).toBe('Brewster');
    expect((component.getByRole('textbox', { name: 'Email' }) as HTMLInputElement).value).toBe('taylor@example.com');
    expect((component.getByRole('button', { name: 'Save' }) as HTMLButtonElement).disabled).toBeTrue();
    expect((component.getByRole('button', { name: 'Reset' }) as HTMLButtonElement).disabled).toBeTrue();
  });

  it('should reset edited fields to the loaded registration details', async () => {
    await fireEvent.input(component.getByRole('textbox', { name: 'First Name' }), {
      target: { value: 'Changed' }
    });
    expect((component.getByRole('button', { name: 'Reset' }) as HTMLButtonElement).disabled).toBeFalse();

    await fireEvent.click(component.getByRole('button', { name: 'Reset' }));

    expect((component.getByRole('textbox', { name: 'First Name' }) as HTMLInputElement).value).toBe('Taylor');
    expect(instance.form.pristine).toBeTrue();
  });

  it('should save valid registration changes for the signed-in user', async () => {
    userService.updateUserDetails.and.callFake((_username, details) => of(details));
    await fireEvent.input(component.getByRole('textbox', { name: 'First Name' }), {
      target: { value: 'Updated' }
    });

    await fireEvent.click(component.getByRole('button', { name: 'Save' }));
    await fixture.whenStable();

    expect(userService.updateUserDetails).toHaveBeenCalledWith('user', {
      id: 1,
      firstName: 'Updated',
      surname: 'Brewster',
      email: 'taylor@example.com'
    });
    expect(messageService.success).toHaveBeenCalledWith('User Registration has been update');
    expect(instance.form.pristine).toBeTrue();
  });
});
