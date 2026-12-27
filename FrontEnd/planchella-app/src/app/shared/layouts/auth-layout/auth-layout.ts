import { Component } from '@angular/core';
import { RouterOutlet } from '@angular/router';
import { GridDotsBgComponent } from '../../components/grid-dots-bg/grid-dots-bg';

@Component({
  selector: 'app-auth-layout',
  standalone: true,
  imports: [RouterOutlet, GridDotsBgComponent],
  templateUrl: './auth-layout.html',
  styleUrl: './auth-layout.css',
})
export class AuthLayoutComponent {}
