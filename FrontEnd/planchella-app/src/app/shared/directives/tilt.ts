import { Directive, ElementRef, HostListener, Input } from '@angular/core';

/**
 * Pointer-tracked perspective tilt: the element tips toward the cursor like a
 * sheet of paper held at an angle. Sets --tilt-x / --tilt-y (deg) custom
 * properties on pointermove; the consumer applies them, e.g.
 * transform: perspective(900px) rotateX(var(--tilt-x, 0deg)) rotateY(var(--tilt-y, 0deg));
 */
@Directive({ selector: '[appTilt]' })
export class TiltDirective {
  /** Maximum tilt in degrees at the element's corners. */
  @Input() appTilt: number | string = 5;

  private get strength(): number {
    const n = Number(this.appTilt);
    return Number.isFinite(n) && n > 0 ? n : 5;
  }

  constructor(private el: ElementRef<HTMLElement>) {}

  @HostListener('pointermove', ['$event'])
  onPointerMove(event: PointerEvent) {
    if (window.matchMedia('(prefers-reduced-motion: reduce)').matches) return;

    const rect = this.el.nativeElement.getBoundingClientRect();
    if (!rect.width || !rect.height) return;

    const px = (event.clientX - rect.left) / rect.width - 0.5;
    const py = (event.clientY - rect.top) / rect.height - 0.5;

    this.el.nativeElement.style.setProperty('--tilt-y', `${(px * this.strength).toFixed(2)}deg`);
    this.el.nativeElement.style.setProperty('--tilt-x', `${(-py * this.strength).toFixed(2)}deg`);
  }

  @HostListener('pointerleave')
  onPointerLeave() {
    this.el.nativeElement.style.setProperty('--tilt-x', '0deg');
    this.el.nativeElement.style.setProperty('--tilt-y', '0deg');
  }
}
