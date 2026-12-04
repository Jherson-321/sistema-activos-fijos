import { Component } from '@angular/core';

@Component({
  selector: 'app-menu-page',
  template: `<section class="menu-page"><h1>MENÚ PRINCIPAL</h1><p>Selecciona una opción del menú para continuar.</p><p>Para volver a Oficinas y Responsables, usa esa opción del menú lateral.</p></section>`,
  styles: [`.menu-page{min-height:100%;box-sizing:border-box;padding:18px;background:#e9f3fb;color:#123b5e;font:14px Arial,sans-serif}.menu-page h1{margin:0;padding:12px;color:white;background:linear-gradient(#4687b7,#064169);font-size:16px;text-align:center}.menu-page p{margin:14px 8px;padding:10px;border-left:4px solid #276a98;background:#fff}`]
})
export class MenuPage {}
