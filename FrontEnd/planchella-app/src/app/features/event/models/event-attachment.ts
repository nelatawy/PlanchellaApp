import { MimeType } from "../../../shared/models/Enums";

export interface EventAttachment {
    id : string,
    fileName : string,
    mimeType : MimeType,
    size: number
}