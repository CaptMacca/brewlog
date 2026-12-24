import { ComponentFixture, TestBed, waitForAsync } from '@angular/core/testing';

import { BrewDetailComponent } from '@app/brew/components/brew-detail/brew-detail.component';
import { fireEvent, render, RenderResult } from '@testing-library/angular';
import { Location } from '@angular/common';
import { Router } from '@angular/router';
import { DebugElement, EventEmitter } from '@angular/core';
import { BrewService } from '@app/brew/services/brew.service';
import { NgxsModule, Store } from '@ngxs/store';
import { mockAuthService, MockAuthState, MockRecipeService, MockRecipeState } from '@app/recipe/spec/mock.recipe.components';
import { mockBrew, MockBrewService, MockBrewState } from '@app/brew/spec/mock.brews.components';
import { UiModule } from '@app/common/ui/ui.module';
import { HttpClientModule } from '@angular/common/http';
import { RouterTestingModule } from '@angular/router/testing';
import { ReactiveFormsModule } from '@angular/forms';
import { RxReactiveFormsModule } from '@rxweb/reactive-form-validators';
import { MeasurementService } from '@app/brew/services/measurement.service';
import { RecipeService } from '@app/recipe/services/recipe.service';
import { BrewResolverService } from '@app/brew/services/brew-resolver.service';
import { AuthService } from '@app/auth/services/auth.service';
import { en_US, NZ_I18N } from 'ng-zorro-antd/i18n';
import { BrewMeasurementsComponent } from '@app/brew/components/brew-detail/subcomponents/brew-measurements/brew-measurements.component';
import { BrewNotesComponent } from '@app/brew/components/brew-detail/subcomponents/brew-notes/brew-notes.component';
import { BrewSessionComponent } from '@app/brew/components/brew-detail/subcomponents/brew-session/brew-session.component';
import { of } from 'rxjs';
import { NzMessageService } from 'ng-zorro-antd/message';
import { NzModalService } from 'ng-zorro-antd/modal';

describe('BrewDetailComponent', () => {
  let component: RenderResult<BrewDetailComponent>
  let location: Location
  let fixture: ComponentFixture<BrewDetailComponent>
  let debugElement: DebugElement
  let instance: BrewDetailComponent
  let brewService: BrewService

  const renderOptions = {
    imports: [
      NgxsModule.forRoot([MockAuthState, MockRecipeState, MockBrewState]),
      UiModule,
      HttpClientModule,
      RouterTestingModule,
      ReactiveFormsModule,
      ReactiveFormsModule,
      RxReactiveFormsModule,
      UiModule,
    ],
    routes: [
      {
        path: 'main',
        children: [
          {
            path: 'brews',
            children: [
              { path: ':id', component: BrewDetailComponent },
            ]
          }
        ]
      }
    ],
    declarations: [
      BrewMeasurementsComponent,
      BrewNotesComponent,
      BrewSessionComponent,
    ],
    exports: [
      BrewMeasurementsComponent,
      BrewNotesComponent,
      BrewSessionComponent,
    ],
    providers: [
      MeasurementService,
      {
        provide: RecipeService,
        useClass: MockRecipeService
      },
      BrewResolverService,
      {
        provide: AuthService,
        useValue: mockAuthService
      },
      {
        provide: BrewService,
        useClass: MockBrewService
      },
      { provide: NZ_I18N, useValue: en_US },
      Store,
    ],
  }

  beforeEach(async() => {
    component = await render(BrewDetailComponent, renderOptions)
    fixture = component.fixture
    instance = fixture.componentInstance as BrewDetailComponent
    debugElement = fixture.debugElement
    location = TestBed.inject(Location)
    brewService = TestBed.inject(BrewService)
    spyOnProperty(instance, 'brew$').and.returnValue(of(mockBrew));
  })


  it('should create', () => {
    expect(component).toBeTruthy();
  });

  it('should add a measurement and mark the form dirty', async () => {
    expect(instance.measurementsFormArray.length).toBe(0);

    await fireEvent.click(component.getByRole('tab', { name: 'Measurements' }));
    await fireEvent.click(component.getByRole('button', { name: 'Add' }));

    expect(instance.measurementsFormArray.length).toBe(1);
    expect(instance.measurementsFormArray.at(0).value.value).toBe(0);
    expect(instance.brewForm.dirty).toBeTrue();
  });

  it('should remove an unsaved measurement and mark the form pristine', () => {
    instance.addMeasurement();
    expect(instance.measurementsFormArray.length).toBe(1);
    const successSpy = spyOn(TestBed.inject(NzMessageService), 'success');

    instance.deleteMeasurement(0);

    expect(instance.measurementsFormArray.length).toBe(0);
    expect(instance.brewForm.pristine).toBeTrue();
    expect(successSpy).toHaveBeenCalledWith('Measurement removed');
  });

  it('should save a dirty brew', async () => {
    const updateSpy = spyOn(brewService, 'updateBrew').and.returnValue(of(mockBrew));
    const successSpy = spyOn(TestBed.inject(NzMessageService), 'success');

    instance.brewForm.markAsDirty();
    expect(instance.brewForm.valid).toBeTrue();
    await fireEvent.click(component.getByRole('button', { name: 'Save' }));

    expect(updateSpy).toHaveBeenCalledWith(mockBrew.id, jasmine.objectContaining({
      id: mockBrew.id,
      recipeName: mockBrew.recipeName
    }));
    expect(successSpy).toHaveBeenCalledWith('The brew session details have been updated');
  });

  it('should delete the brew after confirmation', async () => {
    const deleteSpy = spyOn(brewService, 'deleteBrew').and.returnValue(of([mockBrew]));
    const successSpy = spyOn(TestBed.inject(NzMessageService), 'success');
    const confirmSpy = spyOn(TestBed.inject(NzModalService), 'confirm');
    const navigateSpy = spyOn(TestBed.inject(Router), 'navigate').and.returnValue(Promise.resolve(true));

    await fireEvent.click(component.getByRole('button', { name: 'Delete' }));

    expect(confirmSpy).toHaveBeenCalled();
    const confirmOptions = confirmSpy.calls.mostRecent().args[0];
    expect(confirmOptions.nzTitle).toBe('Are you sure delete this brew session?');
    const onConfirm = confirmOptions.nzOnOk;
    if (onConfirm instanceof EventEmitter) {
      onConfirm.emit();
    } else if (onConfirm) {
      onConfirm(undefined);
    } else {
      fail('Expected the delete confirmation to provide an OK callback');
    }

    expect(deleteSpy).toHaveBeenCalledWith(mockBrew.id);
    expect(successSpy).toHaveBeenCalledWith('Brew Session deleted');
    expect(navigateSpy).toHaveBeenCalledWith(['/main/brews']);
  });
});
