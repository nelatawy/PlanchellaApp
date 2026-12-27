import {
  AfterViewInit,
  Component,
  EventEmitter,
  Input,
  OnChanges,
  OnDestroy,
  Output,
  SimpleChanges,
} from '@angular/core';
import { MapService } from '../../services/map.service';
import * as L from 'leaflet';

@Component({
  selector: 'app-map',
  standalone: true,
  template: `<div [attr.id]="mapId" class="map-container"></div>`,
  styles: [
    `
      :host {
        display: block;
        width: 100%;
        height: 100%;
      }
      .map-container {
        width: 100%;
        height: 100%;
        min-height: 220px;
        border-radius: var(--radius-sm);
        border: 1px solid var(--border-subtle);
        overflow: hidden;
        background: var(--bg-input);
      }
    `,
  ],
})
export class MapComponent implements AfterViewInit, OnChanges, OnDestroy {
  private static nextId = 0;
  readonly mapId = `app-map-${MapComponent.nextId++}`;

  /** Initial center. When set, a marker is placed there. */
  @Input() center?: [number, number];
  /** Fallback center when no center is given and geolocation is off/unavailable. */
  @Input() defaultCenter: [number, number] = [31.2001, 29.9187];
  @Input() markerTitle?: string;
  /** True: clicks move the marker and emit locationPicked. False: display only. */
  @Input() interactive = true;
  /** Read-only display: no picking, and pan/zoom interactions are disabled. */
  @Input() readOnly = false;
  /** Try the user's geolocation when no center is provided. */
  @Input() locateUser = false;

  @Output() locationPicked = new EventEmitter<{ lat: number; lng: number }>();

  private map?: L.Map;
  private marker?: L.Marker;
  private lastCenter?: [number, number];

  constructor(private mapService: MapService) {}

  async ngAfterViewInit() {
    let initial = this.center ?? this.defaultCenter;
    let located = false;

    if (!this.center && this.locateUser) {
      try {
        initial = await this.mapService.getCurrentLocation();
        located = true;
      } catch {
        // Geolocation unavailable — keep the default center.
      }
    }

    this.lastCenter = initial;
    this.map = this.mapService.initMap(this.mapId, initial);

    if (this.readOnly) {
      this.map.dragging.disable();
      this.map.scrollWheelZoom.disable();
      this.map.doubleClickZoom.disable();
      this.map.boxZoom.disable();
      this.map.keyboard.disable();
      this.map.touchZoom.disable();
    }

    if (this.interactive && !this.readOnly) {
      this.map.on('click', (e: L.LeafletMouseEvent) => {
        const latlng: [number, number] = [e.latlng.lat, e.latlng.lng];
        this.placeMarker(latlng);
        this.locationPicked.emit({ lat: e.latlng.lat, lng: e.latlng.lng });
      });
    }

    if (this.center || located) {
      this.placeMarker(initial);
    }

    if (located) {
      this.locationPicked.emit({ lat: initial[0], lng: initial[1] });
    }
  }

  ngOnChanges(changes: SimpleChanges) {
    if (!changes['center'] || !this.map || !this.center) return;
    const c = this.center;
    if (this.lastCenter && c[0] === this.lastCenter[0] && c[1] === this.lastCenter[1]) return;
    this.map.setView(c);
    this.placeMarker(c);
  }

  ngOnDestroy() {
    this.map?.remove();
  }

  private placeMarker(latlng: [number, number]) {
    this.lastCenter = latlng;
    if (this.marker) {
      this.marker.setLatLng(latlng);
    } else if (this.map) {
      this.marker = this.mapService.addMarker(this.map, latlng, this.markerTitle);
    }
  }
}
