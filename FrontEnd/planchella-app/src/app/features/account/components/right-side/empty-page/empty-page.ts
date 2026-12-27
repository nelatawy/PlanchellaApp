import { Component, Input } from '@angular/core';
import { LucideAngularModule, LucideIconData } from 'lucide-angular';

@Component({
  selector: 'app-empty-page',
  imports: [LucideAngularModule],
  templateUrl: './empty-page.html',
  styleUrl: './empty-page.css',
})
export class EmptyPage {

  @Input()
  icon: LucideIconData | undefined;

  @Input()
  title: string | undefined;

  @Input()
  subTitle: string | undefined;
}
