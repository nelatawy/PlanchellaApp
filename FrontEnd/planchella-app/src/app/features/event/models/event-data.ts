import { EventSize, EventType } from '../../../shared/models/Enums';
import { EventAttachment } from './event-attachment';
import { EventAuthorData } from './event-author-data';


// export interface EventData {
//   id?: string,
//   eventType: EventType,
//   eventSize: EventSize,
//   authorData: EventAuthorData,
//   title: string,
//   description: string,
//   creationDate: Date | string | number,
//   upVotesCount?: number,
//   downVotesCount?: number,
//   eventStartDate: Date | string | number,
//   eventEndDate: Date | string | number,
//   attachments?: EventAttachment[]
// }

export interface EventData {
  id?: number,
  eventType: EventType,
  eventSize: EventSize,
  authorId: number,
  communityId: number,
  title: string,
  description: string,
  creationDate: Date | string | number,
  upvoteCount?: number,
  downvoteCount?: number,
  eventStartDate: Date | string | number,
  eventEndDate: Date | string | number,
  voteType?: 'NONE' | 'UPVOTE' | 'DOWNVOTE',
  isStarred?: boolean,
  hasTime?: boolean,
  expirationDate?: Date,
  customUrl?: string,
  latitude?: number,
  longitude?: number,
  hasLocation?: boolean,
  attachments?: EventAttachment[]
}