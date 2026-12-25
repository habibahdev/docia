import {Injectable, inject, signal} from '@angular/core';
import {firstValueFrom} from 'rxjs';
import {ApiError} from '../interceptors/error.interceptor';
import {Message} from '../models/conversation.model';
import {ConversationApi} from './conversation-api';

const STORAGE_KEY = 'conversationId';

@Injectable({providedIn: 'root'})
export class ChatStore {
  private readonly api = inject(ConversationApi);
  private id = localStorage.getItem(STORAGE_KEY);

  readonly messages = signal<Message[]>([]);
  readonly loading = signal(false);
  readonly error = signal<string|null>(null);

  async load(): Promise<void> {
    const id = this.id;
    if (id) {
      await this.run(async () => {
        const conversation = await firstValueFrom(this.api.get(id));
        this.messages.set(conversation.messages);
      })
    }
  }

  send(question: string): Promise<boolean> {
    return this.run(async () => {
      const id = this.id ?? (await this.createConversation());
      const reply = await firstValueFrom(this.api.ask(id, question));
      const userMessage: Message = {
        role: 'USER', content: question, sources: [], createdAt: new Date().toISOString()
      };
      this.messages.update(list => [...list, userMessage, reply]);
    });
  }

  reset(): void {
    this.id = null;
    localStorage.removeItem(STORAGE_KEY);
    this.messages.set([]);
    this.error.set(null);
  }

  async delete(): Promise<void> {
    const id = this.id;
    if (id && !(await this.run(() =>
      firstValueFrom(this.api.delete(id))))) {
        return;
      }
    this.reset();
  }

  private async createConversation(): Promise<string> {
    const {id} = await firstValueFrom(this.api.create());
    this.id = id;
    localStorage.setItem(STORAGE_KEY, id);
    return id;
  }

  private async run(action: () => Promise<unknown>): Promise<boolean> {
    this.loading.set(true);
    this.error.set(null);
    try {
      await action();
      return true;
    } catch (e) {
      if (e instanceof ApiError && e.status === 404) {
        this.reset();
      }
      this.error.set(e instanceof Error ? e.message: 'Erreur inattendue');
      return false;
    } finally {
      this.loading.set(false);
    }
  }
}
