import { Directive, TemplateRef, ViewContainerRef, effect, inject, input } from '@angular/core';
import { AuthService } from '../core/auth.service';
import { Rol } from '../core/modelos';

@Directive({ selector: '[appSiRol]' })
export class SiRolDirective {
  private readonly auth = inject(AuthService);
  private readonly plantilla = inject(TemplateRef<unknown>);
  private readonly vista = inject(ViewContainerRef);

  readonly appSiRol = input.required<Rol[]>();

  constructor() {
    effect(() => {
      // TODO paso 6: mostrar la plantilla solo si hay sesión y el usuario tiene uno de los roles.
      this.vista.clear();
      this.vista.createEmbeddedView(this.plantilla);
    });
  }
}
