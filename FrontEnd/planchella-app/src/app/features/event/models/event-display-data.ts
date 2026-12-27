import { EventData } from './event-data';
import { User } from '../../account/models/user';

export interface EventDisplayData {
    event: EventData;
    author: User;
}
