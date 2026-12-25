import {HttpClient} from '@angular/common/http';
import {Injectable, inject} from '@angular/core';
import {Conversation, Message} from '../models/conversation.model';

@Injectable({providedIn: 'root'})
export class ConversationApi {
  private readonly http = inject(HttpClient);
  private readonly url = '/api/conversations';

  create() {
    return this.http.post<Conversation>(this.url, {});
  }

  get(id: string) {
    return this.http.get<Conversation>(`${this.url}/${id}`);
  }

  ask(id: string, content: string) {
    return this.http.post<Message>(`${this.url}/${id}/messages`, {content});
  }

  delete(id: string) {
    return this.http.delete<void>(`${this.url}/${id}`);
  }
}
