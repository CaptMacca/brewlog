import { Injectable } from '@angular/core';
import { ActivatedRouteSnapshot, Router } from '@angular/router';
import { map, Observable, of } from 'rxjs';
import { Store } from '@ngxs/store';
import { LoadBrew } from '@app/brew/state/brew.actions';
import { Brew } from '@app/brew/model';

@Injectable()
export class BrewResolverService  {

  constructor(private router: Router, private readonly store: Store) { }

  resolve(route: ActivatedRouteSnapshot): Observable<Brew> {
    const id = +route.paramMap.get('id');
    if (isNaN(id)) {
      this.router.navigate(['/main/brews']);
      return of(null);
    } else {
      return this.store.dispatch(new LoadBrew(id)).pipe(
        map(() => this.store.selectSnapshot(state => state.getBrew))
      );
    }
  }
}
