import { Component, signal } from '@angular/core';
import {ChatPage} from './features/chat/chat-page';

@Component({
  imports: [ChatPage],
  selector: 'app-root',
  template: '<app-chat-page/>',
})
export class App {}
