import {
  AfterViewInit,
  Component,
  ElementRef,
  NgZone,
  OnDestroy,
  ViewChild,
} from '@angular/core';

@Component({
  selector: 'app-grid-dots-bg',
  standalone: true,
  template: `<canvas #canvas class="grid-dots-canvas" aria-hidden="true"></canvas>`,
  styles: [
    `
      :host {
        position: fixed;
        inset: 0;
        z-index: 0;
        pointer-events: none;
        display: block;
      }
      .grid-dots-canvas {
        width: 100%;
        height: 100%;
        display: block;
      }
    `,
  ],
})
export class GridDotsBgComponent implements AfterViewInit, OnDestroy {
  @ViewChild('canvas', { static: true }) canvasRef!: ElementRef<HTMLCanvasElement>;

  private ctx: CanvasRenderingContext2D | null = null;
  private rafId = 0;
  private width = 0;
  private height = 0;
  private dpr = 1;
  private pointerX = -9999;
  private pointerY = -9999;
  private reducedMotion = false;
  private baseColor = '#23352D';
  private accentRgb = '184, 242, 39';
  private time = 0;

  constructor(private ngZone: NgZone) {}

  ngAfterViewInit(): void {
    const canvas = this.canvasRef.nativeElement;
    this.ctx = canvas.getContext('2d');
    this.reducedMotion = window.matchMedia('(prefers-reduced-motion: reduce)').matches;
    this.readThemeTokens();
    this.resize();

    window.addEventListener('resize', this.onResize);
    window.addEventListener('pointermove', this.onPointerMove, { passive: true });
    window.addEventListener('pointerleave', this.onPointerLeave);

    if (this.reducedMotion) {
      this.drawFrame();
    } else {
      this.ngZone.runOutsideAngular(() => {
        const loop = () => {
          this.time += 0.014;
          this.drawFrame();
          this.rafId = requestAnimationFrame(loop);
        };
        this.rafId = requestAnimationFrame(loop);
      });
    }
  }

  ngOnDestroy(): void {
    if (this.rafId) {
      cancelAnimationFrame(this.rafId);
    }
    window.removeEventListener('resize', this.onResize);
    window.removeEventListener('pointermove', this.onPointerMove);
    window.removeEventListener('pointerleave', this.onPointerLeave);
  }

  private readThemeTokens(): void {
    const styles = getComputedStyle(document.documentElement);
    const elevated = styles.getPropertyValue('--bg-elevated').trim();
    if (elevated) {
      this.baseColor = elevated;
    }
  }

  private onResize = (): void => {
    this.resize();
    if (this.reducedMotion) {
      this.drawFrame();
    }
  };

  private onPointerMove = (e: PointerEvent): void => {
    this.pointerX = e.clientX;
    this.pointerY = e.clientY;
  };

  private onPointerLeave = (): void => {
    this.pointerX = -9999;
    this.pointerY = -9999;
  };

  private resize(): void {
    const canvas = this.canvasRef.nativeElement;
    this.dpr = Math.min(window.devicePixelRatio || 1, 2);
    this.width = window.innerWidth;
    this.height = window.innerHeight;
    canvas.width = Math.floor(this.width * this.dpr);
    canvas.height = Math.floor(this.height * this.dpr);
    if (this.ctx) {
      this.ctx.setTransform(this.dpr, 0, 0, this.dpr, 0, 0);
    }
  }

  private drawFrame(): void {
    const ctx = this.ctx;
    if (!ctx) return;

    ctx.clearRect(0, 0, this.width, this.height);

    const spacing = 26;
    const influenceRadius = 150;
    const driftX = this.reducedMotion ? 0 : (this.time * 10) % spacing;
    const driftY = this.reducedMotion ? 0 : (this.time * 6) % spacing;

    for (let gx = -spacing; gx < this.width + spacing; gx += spacing) {
      for (let gy = -spacing; gy < this.height + spacing; gy += spacing) {
        let x = gx + driftX;
        let y = gy + driftY;

        const dx = x - this.pointerX;
        const dy = y - this.pointerY;
        const dist = Math.hypot(dx, dy);

        let radius = 1.25;
        if (dist < influenceRadius && dist > 0.001) {
          const factor = 1 - dist / influenceRadius;
          const push = factor * 6;
          x += (dx / dist) * push;
          y += (dy / dist) * push;
          radius = 1.25 + factor * 1.4;
          ctx.fillStyle = `rgba(${this.accentRgb}, ${0.22 + factor * 0.68})`;
        } else {
          ctx.fillStyle = this.baseColor;
        }

        ctx.beginPath();
        ctx.arc(x, y, radius, 0, Math.PI * 2);
        ctx.fill();
      }
    }
  }
}
