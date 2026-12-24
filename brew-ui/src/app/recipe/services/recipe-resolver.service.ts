import { Injectable } from '@angular/core';
import { ActivatedRouteSnapshot, Router } from '@angular/router';
import { LoadRecipe } from '@app/recipe/state/recipe.actions';
import { Store } from '@ngxs/store';
import { map, Observable, of } from 'rxjs';
import { Recipe } from '@app/recipe/model';

@Injectable()
export class RecipeResolverService  {
  constructor(
    private router: Router,
    private store: Store,
  ) {}

  resolve(route: ActivatedRouteSnapshot): Observable<Recipe> {
    const id = +route.paramMap.get('id');
    if (isNaN(+id)) {
      this.router.navigate(['/main/recipes']);
      return of(null);
    } else {
      return this.store
        .dispatch(new LoadRecipe(+id))
        .pipe(map(() => this.store.selectSnapshot((state) => state.getRecipe)));
    }
   }
}
