import { EventData } from '../models/event-data';
import { Injectable } from '@angular/core';
import { HttpClient, HttpHeaders } from '@angular/common/http';
import { firstValueFrom } from 'rxjs';

@Injectable({ providedIn: "root" })
export class EventDataService {
  private apiUrl = 'http://localhost:8080/api/v1/event';

  constructor(private http: HttpClient) { }

  private getHeaders(): HttpHeaders {
    const token = localStorage.getItem('authToken');
    return new HttpHeaders({
      'Content-Type': 'application/json',
      Authorization: `Bearer ${token}`,
      'ngrok-skip-browser-warning': 'true',
    });
  }



  // Create new event (PUT)
  async createEvent(eventData: EventData): Promise<any> {
    try {
      const result = await firstValueFrom(
        this.http.put(this.apiUrl, eventData)
      );
      console.log('Event created successfully:', result);
      return result;
    } catch (err) {
      console.error('Error creating event:', err);
      throw err;
    }
  }

  // Get single event by ID (GET)
  async getEvent(eventId: number): Promise<any> {
    try {
      const result = await firstValueFrom(
        this.http.get(`${this.apiUrl}/${eventId}`)
      );
      return result;
    } catch (err) {
      console.error('Error fetching event:', err);
      throw err;
    }
  }

  // Update existing event (PATCH)
  async updateEvent(eventId: number, eventData: EventData): Promise<any> {
    try {
      const result = await firstValueFrom(
        this.http.patch(`${this.apiUrl}/${eventId}`, eventData)
      );
      console.log('Event updated successfully:', result);
      return result;
    } catch (err) {
      console.error('Error updating event:', err);
      throw err;
    }
  }

  // Delete event (DELETE)
  async deleteEvent(eventId: number): Promise<any> {
    try {
      const result = await firstValueFrom(
        this.http.delete(`${this.apiUrl}/${eventId}`)
      );
      console.log('Event deleted successfully:', result);
      return result;
    } catch (err) {
      console.error('Error deleting event:', err);
      throw err;
    }
  }

  // Get events by author (GET)
  async getEventsByAuthor(userId: number, count: number = 10, offset: number = 0): Promise<any> {
    try {
      const result = await firstValueFrom(
        this.http.get(`${this.apiUrl}/author/${userId}?count=${count}&offset=${offset}`)
      );
      return result;
    } catch (err) {
      console.error('Error fetching author events:', err);
      throw err;
    }
  }

  // Upvote event (POST)
  async upvoteEvent(eventId: number): Promise<any> {
    try {
      const result = await firstValueFrom(
        this.http.post(`${this.apiUrl}/${eventId}/upvote`, {})
      );
      console.log('Event upvoted successfully:', result);
      return result;
    } catch (err) {
      console.error('Error upvoting event:', err);
      throw err;
    }
  }

  // Downvote event (POST)
  async downvoteEvent(eventId: number): Promise<any> {
    try {
      const result = await firstValueFrom(
        this.http.post(`${this.apiUrl}/${eventId}/downvote`, {})
      );
      console.log('Event downvoted successfully:', result);
      return result;
    } catch (err) {
      console.error('Error downvoting event:', err);
      throw err;
    }
  }

  // Remove vote from event (POST)
  async unvoteEvent(eventId: number): Promise<any> {
    try {
      const result = await firstValueFrom(
        this.http.post(`${this.apiUrl}/${eventId}/unvote`, {})
      );
      console.log('Vote removed successfully:', result);
      return result;
    } catch (err) {
      console.error('Error removing vote:', err);
      throw err;
    }
  }

  // Toggle star on event (POST)
  async toggleStarEvent(eventId: number): Promise<any> {
    try {
      const result = await firstValueFrom(
        this.http.post(`${this.apiUrl}/${eventId}/star`, {})
      );
      console.log('Event star toggled successfully:', result);
      return result;
    } catch (err) {
      console.error('Error toggling star:', err);
      throw err;
    }
  }
}
