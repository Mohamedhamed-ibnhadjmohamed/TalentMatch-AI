export type ChatRole = 'user' | 'assistant' | 'error';

/** Un message affiche dans la conversation. */
export interface ChatMessage {
  readonly id: string;
  readonly role: ChatRole;
  readonly content: string;
  readonly sentAt: Date;
}
