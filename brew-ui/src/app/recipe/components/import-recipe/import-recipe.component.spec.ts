import { ComponentFixture, TestBed } from '@angular/core/testing';

import { ImportRecipeComponent } from './import-recipe.component';
import { fireEvent, render, RenderResult, screen } from '@testing-library/angular';
import { UiModule } from '@app/common/ui/ui.module';
import { HttpClientTestingModule } from '@angular/common/http/testing';
import { HttpTestingController } from '@angular/common/http/testing';
import { NgxsModule, Store } from '@ngxs/store';
import { mockAuthService, MockAuthState, MockRecipeService, MockRecipeState } from '@app/recipe/spec/mock.recipe.components';
import { DebugElement } from '@angular/core';
import { AuthService } from '@app/auth/services/auth.service';
import { RecipeService } from '@app/recipe/services/recipe.service';
import { Location } from '@angular/common';
import userEvent from '@testing-library/user-event';
import { NzMessageService } from 'ng-zorro-antd/message';
import { NzUploadFile } from 'ng-zorro-antd/upload';
import { LoadRecipes } from '@app/recipe/state/recipe.actions';
import { environment } from '@env/environment';

describe('ImportRecipeComponent', () => {
  let component: RenderResult<ImportRecipeComponent>;
  let location: Location;
  let fixture: ComponentFixture<ImportRecipeComponent>;
  let debugElement: DebugElement;
  let instance: ImportRecipeComponent;
  let recipeComponentSpy;
  let http: HttpTestingController;
  let messageService: jasmine.SpyObj<NzMessageService>;

  beforeEach(async () => {
    recipeComponentSpy = jasmine.createSpy();
    messageService = jasmine.createSpyObj<NzMessageService>('NzMessageService', ['success', 'error']);
    component = await render(ImportRecipeComponent, {
      imports: [
        NgxsModule.forRoot([MockRecipeState, MockAuthState]),
        UiModule,
        HttpClientTestingModule,
      ],
      routes: [
        {
          path: 'main',
          children: [
            {
              path: 'recipes',
              children: [
                { path: ':id', component: recipeComponentSpy }
              ]
            }
          ]
        }
      ],
      providers: [
        Store,
        {
          provide: AuthService,
          useValue: mockAuthService
        },
        {
          provide: RecipeService,
          useClass: MockRecipeService
        },
        {
          provide: NzMessageService,
          useValue: messageService
        },
      ]
    });
  });

  beforeEach(() => {
    fixture = component.fixture;
    debugElement = fixture.debugElement;
    location = TestBed.inject(Location);
    instance = fixture.componentInstance as ImportRecipeComponent;
    http = TestBed.inject(HttpTestingController);
  });

  afterEach(() => {
    http.verify();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });


  it('should upload a selected recipe file and refresh recipes on success', async () => {
    const file = Object.assign(
      new File(['recipe data'], 'mybeer.xml', { type: 'application/xml' }),
      { uid: 'recipe-file' }
    ) as unknown as NzUploadFile;
    const store = TestBed.inject(Store);
    const dispatchSpy = spyOn(store, 'dispatch').and.callThrough();

    expect(instance.beforeUpload(file as NzUploadFile)).toBeFalse();
    fixture.detectChanges();
    const uploadButton = component.getByRole('button', { name: 'Start Upload' }) as HTMLButtonElement;
    expect(uploadButton.disabled).toBeFalse();

    await fireEvent.click(uploadButton);
    expect(instance.uploading).toBeTrue();

    const request = http.expectOne(environment.recipeUploadApiUrl);
    expect(request.request.method).toBe('POST');
    const formData = request.request.body as FormData;
    expect(formData.get('user')).toBe('user');
    expect((formData.get('files') as File).name).toBe('mybeer.xml');

    request.flush({});

    expect(messageService.success).toHaveBeenCalledWith('All Recipe file(s) have been uploaded');
    expect(dispatchSpy).toHaveBeenCalledWith(jasmine.any(LoadRecipes));
    expect(instance.uploading).toBeFalse();
    expect(instance.fileList).toEqual([]);
  });

});
