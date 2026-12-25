export interface MessageSource {
  version: string;
  section: string;
  file: string;
}

export interface Message {
  role: 'USER' | 'ASSISTANT';
  content: string;
  sources: MessageSource[];
  createdAt: string;
}

export interface Conversation {
  id: string;
  createdAt: string;
  messages: Message[];
}
