import {Component, computed, input} from '@angular/core';
import {marked} from 'marked';
import {Message} from '../../core/models/conversation.model';
import {CodeBlock} from '../../shared/code-block';

@Component({
  selector: 'app-message-item',
  imports: [CodeBlock],
  template: `
    <article [class.user]="message().role === 'USER'">
      @for (part of parts(); track $index) {
        @if (part.code !== null) {
          <app-code-block [code]="part.code" />
        } @else {
          <div [innerHTML]="part.html"></div>
        }
      }
      @if (message().sources.length) {
        <details>
          <summary>Sources</summary>
          <ul>
            @for (source of message().sources; track $index) {
              <li>{{ source.section }} ({{ source.file }}, {{ source.version }})</li>
            }
          </ul>
        </details>
      }
    </article>
  `
})
export class MessageItem {
  readonly message = input.required<Message>();

  readonly parts = computed(() =>
    marked.lexer(this.message().content).map(token =>
      token.type === 'code'
        ? {code: token['text'] as string, html: ''}
        : {code: null, html: marked.parser([token])}
    ),
  );
}
