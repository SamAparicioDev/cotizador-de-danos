import { ChangeDetectionStrategy, Component, computed, inject, Input } from '@angular/core';
import { CommonModule } from '@angular/common';
import { RouterLink, RouterLinkActive } from '@angular/router';
import { LucideAngularModule } from 'lucide-angular';
import {
  FileText, FileCheck, Building2, Shield, Percent,
  Users, Settings, Bell, Search, ChevronRight, LogOut
} from 'lucide-angular';
import { AuthService } from '../../../core/auth/auth.service';

export interface NavItem {
  id: string;
  label: string;
  icon: string;
  route: string;
  roles: string[];
  enabled: boolean;
}

export interface NavGroup {
  label: string;
  items: NavItem[];
  roles: string[];
}

const ALL_NAV_GROUPS: NavGroup[] = [
  {
    label: 'Operación',
    roles: ['EJECUTIVO_CUENTA', 'ADMINISTRADOR'],
    items: [
      { id: 'cotizaciones', label: 'Cotizaciones',     icon: 'file-text',  route: '/cotizador',        roles: ['EJECUTIVO_CUENTA', 'ADMINISTRADOR'], enabled: true  },
      { id: 'polizas',      label: 'Pólizas emitidas', icon: 'file-check', route: '/polizas',           roles: ['EJECUTIVO_CUENTA', 'ADMINISTRADOR'], enabled: false },
      { id: 'asegurados',   label: 'Asegurados',       icon: 'building-2', route: '/asegurados',        roles: ['EJECUTIVO_CUENTA', 'ADMINISTRADOR'], enabled: false },
    ],
  },
  {
    label: 'Catálogos',
    roles: ['ADMINISTRADOR'],
    items: [
      { id: 'coberturas', label: 'Coberturas', icon: 'shield',   route: '/admin/coberturas', roles: ['ADMINISTRADOR'], enabled: false },
      { id: 'tarifas',    label: 'Tarifas',    icon: 'percent',  route: '/admin/tarifas',    roles: ['ADMINISTRADOR'], enabled: false },
    ],
  },
  {
    label: 'Configuración',
    roles: ['ADMINISTRADOR'],
    items: [
      { id: 'usuarios', label: 'Usuarios', icon: 'users',    route: '/admin/usuarios', roles: ['ADMINISTRADOR'], enabled: false },
      { id: 'ajustes',  label: 'Ajustes',  icon: 'settings', route: '/admin/ajustes',  roles: ['ADMINISTRADOR'], enabled: false },
    ],
  },
];

@Component({
  selector: 'ohs-shell',
  standalone: true,
  imports: [CommonModule, RouterLink, RouterLinkActive, LucideAngularModule],
  templateUrl: './shell.component.html',
  styleUrl: './shell.component.css',
  changeDetection: ChangeDetectionStrategy.OnPush,
})
export class ShellComponent {
  private auth = inject(AuthService);

  @Input() crumb = '';

  readonly icons = {
    FileText, FileCheck, Building2, Shield, Percent,
    Users, Settings, Bell, Search, ChevronRight, LogOut,
  };

  /** Nombre para mostrar: parte del email antes del @ con formato */
  readonly userName = computed(() => {
    const email = this.auth.email();
    if (!email) return 'Usuario';
    const local = email.split('@')[0];
    return local.replace(/[._-]/g, ' ');
  });

  /** Etiqueta amigable del rol */
  readonly userRole = computed(() => {
    const r = this.auth.role();
    if (r === 'ADMINISTRADOR') return 'Administrador · Daños';
    if (r === 'EJECUTIVO_CUENTA') return 'Ejecutivo · Cuenta';
    return r ?? '';
  });

  /** Iniciales para el avatar */
  readonly userInitials = computed(() => {
    return this.userName()
      .split(' ')
      .slice(0, 2)
      .map(w => w[0]?.toUpperCase() ?? '')
      .join('');
  });

  /** Grupos filtrados según el rol activo */
  readonly filteredNavGroups = computed(() => {
    const role = this.auth.role() ?? '';
    return ALL_NAV_GROUPS
      .filter(g => g.roles.includes(role))
      .map(g => ({ ...g, items: g.items.filter(i => i.roles.includes(role)) }));
  });

  logout(): void {
    this.auth.logout();
  }
}
