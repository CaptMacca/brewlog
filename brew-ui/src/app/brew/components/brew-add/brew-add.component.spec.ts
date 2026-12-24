import { ComponentFixture, TestBed } from '@angular/core/testing';
import { Router } from '@angular/router';

import { BrewAddComponent } from '@app/brew/components/brew-add/brew-add.component';
import { fireEvent, render, RenderResult, screen, within } from '@testing-library/angular';
import { Location } from '@angular/common';
import { DebugElement } from '@angular/core';
import { BrewService } from '@app/brew/services/brew.service';
import { NgxsModule, Store } from '@ngxs/store';
import { mockAuthService, MockAuthState, mockRecipes, MockRecipeState } from '@app/recipe/spec/mock.recipe.components';
import { mockBrew, MockBrewService, MockBrewState } from '@app/brew/spec/mock.brews.components';
import { UiModule } from '@app/common/ui/ui.module';
import { HttpClientModule } from '@angular/common/http';
import { RouterTestingModule } from '@angular/router/testing';
import { BrewDetailComponent } from '@app/brew/components/brew-detail/brew-detail.component';
import { MeasurementService } from '@app/brew/services/measurement.service';
import { RecipeService } from '@app/recipe/services/recipe.service';
import { BrewResolverService } from '@app/brew/services/brew-resolver.service';
import { AuthService } from '@app/auth/services/auth.service';
import { RxReactiveFormsModule } from '@rxweb/reactive-form-validators';
import { ReactiveFormsModule } from '@angular/forms';
import { IntialEstimatesComponent } from '@app/brew/components/brew-add/subcomponents/initial-estimates/intial-estimates.component';
import { SummaryComponent } from '@app/brew/components/brew-add/subcomponents/summary/summary.component';
import { SelectRecipeComponent } from '@app/recipe/components/select-recipe/select-recipe.component';
import { en_US, NZ_I18N } from 'ng-zorro-antd/i18n';
import { NzMessageService } from 'ng-zorro-antd/message';
import { of } from 'rxjs';

describe('BrewAddComponent', () => {
  let component: RenderResult<BrewAddComponent>
  let location: Location
  let fixture: ComponentFixture<BrewAddComponent>
  let debugElement: DebugElement
  let instance: BrewAddComponent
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
      IntialEstimatesComponent,
      SummaryComponent,
      SelectRecipeComponent,
    ],
    exports: [
      IntialEstimatesComponent,
      SummaryComponent,
    ],
    providers: [
      MeasurementService,
      RecipeService,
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
    component = await render(BrewAddComponent, renderOptions)
    fixture = component.fixture
    instance = fixture.componentInstance as BrewAddComponent
    debugElement = fixture.debugElement
    location = TestBed.inject(Location)
    brewService = TestBed.inject(BrewService)
  })

  const inputValues = {
    brewDate: '26/06/2021',
    estPreBoilGravity: '1040',
    estOriginalGravity: '1052',
    estFinalGravity: '1012',
    estFermentVol: '21',
    estBottleVol: '19',
  };

  async function progressToSummary() {
    await fireEvent.click(component.getAllByRole('checkbox')[0]);
    await fireEvent.click(component.getByRole('button', { name: 'Next' }));

    const [day, month, year] = inputValues.brewDate.split('/').map(Number);
    instance.brewForm.patchValue({
      brewDate: new Date(year, month - 1, day),
      estimatedOriginalGravity: inputValues.estOriginalGravity,
      estimatedPreboilGravity: inputValues.estPreBoilGravity,
      estimatedFinalGravity: inputValues.estFinalGravity,
      estimatedFermentVolume: inputValues.estFermentVol,
      estimatedBottleVolume: inputValues.estBottleVol,
    });
    fixture.detectChanges();

    await fireEvent.click(component.getByRole('button', { name: 'Next' }));
  }

  it('should create component', () => {
    expect(component).toBeTruthy()
  })

  it('should enable next button when recipe is selected on page 1', async () => {
    const nextBtn = component.getByRole('button', { name: 'Next' })
    const prevBtn = component.getByRole('button', { name: 'Prev' })
    const checkBoxes = component.getAllByRole('checkbox')
    expect(nextBtn.closest('button').disabled).toBeTrue()
    await fireEvent.click(checkBoxes[0])
    expect(nextBtn.closest('button').disabled).toBeFalse()
    expect(prevBtn.closest('button').disabled).toBeTrue()
  })

  it('should disable next button when recipe is unselected on page 1', async () => {
    const nextBtn = component.getByRole('button', { name: 'Next' })
    const prevBtn = component.getByRole('button', { name: 'Prev' })
    const checkBoxes = component.getAllByRole('checkbox')
    await fireEvent.click(checkBoxes[0])
    expect(nextBtn.closest('button').disabled).toBeFalse()
    await fireEvent.click(checkBoxes[0])
    expect(nextBtn.closest('button').disabled).toBeTrue()
    expect(prevBtn.closest('button').disabled).toBeTrue()
  })

  it('should display the list of recipes on first page', () => {
    const brewsTable = component.getByRole('table')
    const [columnNames, ...rows] = within(brewsTable).getAllByRole('row')
    expect(columnNames.innerText).toContain('Recipe Name')
    expect(columnNames.innerText).toContain('Style')
    expect(columnNames.innerText).toContain('Type')
    expect(rows.length).toEqual(mockRecipes.length)
    expect(screen.getByText(/My First Recipe/i))
    expect(screen.getByText(/My Second Recipe/i))
    expect(screen.getByText(/My Third Recipe/i))
  })

  it('should allow progress to summary when recipe selected and all initial details entered', async () => {
    await progressToSummary();

    expect(instance.selectedRecipe.name).toEqual('My First Recipe');
    expect(instance.brewForm.valid).toBeTrue();
    expect(instance.current).toBe(2);
    expect(component.getByRole('button', { name: 'Brew It' })).toBeTruthy();
  });

  it('should add the brew after confirming Brew It', async () => {
    const createdBrew = { ...mockBrew, id: 6 };
    const saveSpy = spyOn(brewService, 'saveBrew').and.returnValue(of(createdBrew));
    const successSpy = spyOn(TestBed.inject(NzMessageService), 'success');
    const navigateSpy = spyOn(TestBed.inject(Router), 'navigate').and.returnValue(Promise.resolve(true));

    await progressToSummary();
    await fireEvent.click(component.getByRole('button', { name: 'Brew It' }));

    expect(saveSpy).toHaveBeenCalledWith(jasmine.objectContaining({
      brew: jasmine.objectContaining({
        recipeId: mockRecipes[0].id,
        recipeName: mockRecipes[0].name,
        estimatedOriginalGravity: inputValues.estOriginalGravity,
        estimatedPreboilGravity: inputValues.estPreBoilGravity,
        estimatedFinalGravity: inputValues.estFinalGravity,
        estimatedFermentVolume: inputValues.estFermentVol,
        estimatedBottleVolume: inputValues.estBottleVol,
      }),
      recipe: mockRecipes[0],
    }));
    expect(successSpy).toHaveBeenCalledWith('A new brew session has been saved');
    expect(navigateSpy).toHaveBeenCalledWith(['/main/brews/' + createdBrew.id]);
  });
})
