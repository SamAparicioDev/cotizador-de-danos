import { Component, Input, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { RouterLink, RouterLinkActive } from '@angular/router';
import { LucideAngularModule } from 'lucide-angular';
import {
  FileText, FileCheck, Building2, Shield, Percent,
  Users, Settings, Bell, Search, ChevronRight
} from 'lucide-angular';

export interface NavItem {
  id: string;
  label: string;
  icon: string;
  route: string;
}

export interface NavGroup {
  label: string;
  items: NavItem[];
}

@Component({
  selector: 'ohs-shell',
  standalone: true,
  imports: [CommonModule, RouterLink, RouterLinkActive, LucideAngularModule],
  templateUrl: './shell.component.html',
  styleUrl: './shell.component.css',
})
export class ShellComponent implements OnInit {
  @Input() crumb = '';
  @Input() userName = 'María C.';
  @Input() userRole = 'Ejecutiva · Daños';
  @Input() userInitials = 'MC';

  readonly icons = { FileText, FileCheck, Building2, Shield, Percent, Users, Settings, Bell, Search, ChevronRight };

  readonly navGroups: NavGroup[] = [
    {
      label: 'Operación',
      items: [
        { id: 'cotizaciones', label: 'Cotizaciones', icon: 'file-text', route: '/cotizador' },
        { id: 'polizas',      label: 'Pólizas emitidas', icon: 'file-check', route: '/polizas' },
        { id: 'asegurados',   label: 'Asegurados', icon: 'building-2', route: '/asegurados' },
      ],
    },
    {
      label: 'Catálogos',
      items: [
        { id: 'coberturas', label: 'Coberturas', icon: 'shield', route: '/admin/coberturas' },
        { id: 'tarifas',    label: 'Tarifas',    icon: 'percent', route: '/admin/tarifas' },
      ],
    },
    {
      label: 'Configuración',
      items: [
        { id: 'usuarios', label: 'Usuarios', icon: 'users',    route: '/admin/usuarios' },
        { id: 'ajustes',  label: 'Ajustes',  icon: 'settings', route: '/admin/ajustes' },
      ],
    },
  ];

  ngOnInit(): void {}
}
