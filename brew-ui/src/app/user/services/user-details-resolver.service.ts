import { Injectable } from '@angular/core';
import { ActivatedRouteSnapshot, Router } from '@angular/router';
import { map, Observable } from 'rxjs';
import { Store } from '@ngxs/store';
import { GetCurrentUserDetails } from '@app/user/state/user.actions';
import { UserDetails } from '@app/user/model';

@Injectable()
export class UserDetailsResolverService  {

  constructor(private router: Router, private readonly store: Store) { }

  resolve(route: ActivatedRouteSnapshot): Observable<UserDetails> {
      return this.store.dispatch(new GetCurrentUserDetails()).pipe(
        map(() => this.store.selectSnapshot(state => state.getUserDetails))
      );
  }
}
