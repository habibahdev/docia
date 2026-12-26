import {Component, OnInit, inject, signal} from '@angular/core';
import {ChatStore} from '../../core/services/chat.store';
import {MessageItem} from './message-item';

@Component({
  selector: 'app-chat-page',
  imports: [MessageItem],
  template: `
    <header>
      <h1>DocIA</h1>
      <button type="button" (click)="store.reset()" [disabled]="store.loading()">Nouvelle conversation</button>
      <button type="button" (click)="store.delete()" [disabled]="store.loading()">Effacer</button>
    </header>

    @for (message of store.messages(); track $index) {
      <app-message-item [message]="message" />
    } @empty {
      <p>Posez une question sur Spring Framework.</p>
    }
    @if (store.loading()) { <p role="status">Recherche en cours…</p> }
    @if (store.error(); as error) { <p class="error" role="alert">{{ error }}</p> }

    <footer>
      <textarea #field rows="2" maxlength="1000" aria-label="Votre question"
                [value]="question()" [disabled]="store.loading()"
                (input)="question.set(field.value)"
                (keydown.enter)="$event.preventDefault(); send()"></textarea>
      <button type="button" (click)="send()" [disabled]="store.loading() || !question().trim()">Envoyer</button>
    </footer>
  `
})
export class ChatPage implements OnInit {
  readonly store = inject(ChatStore);
  readonly question = signal('');

  ngOnInit(): void {
    void this.store.load();
  }

  async send(): Promise<void> {
    const question = this.question().trim();
    if (question && !this.store.loading() && (await this.store.send(question))) {
      this.question.set('');
    }
  }
}
