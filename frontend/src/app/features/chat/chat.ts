import { Component, ElementRef, inject, signal, viewChild } from '@angular/core';
import { FormControl, FormGroup, ReactiveFormsModule, Validators } from '@angular/forms';
import { ActivatedRoute } from '@angular/router';
import { ChatMessage } from '../../core/models/chat.model';
import { ChatService } from '../../core/services/chat.service';
import { ToastService } from '../../core/services/toast.service';
import { Icon } from '../../shared/components/icon/icon';

@Component({
  selector: 'app-chat',
  imports: [ReactiveFormsModule, Icon],
  templateUrl: './chat.html',
  styleUrl: './chat.css',
})
export class Chat {
  private readonly chatService = inject(ChatService);
  private readonly toastService = inject(ToastService);
  private readonly route = inject(ActivatedRoute);
  private readonly scrollAnchor = viewChild<ElementRef<HTMLElement>>('scrollAnchor');
  private messageCounter = 0;

  readonly form = new FormGroup({
    message: new FormControl('', {
      nonNullable: true,
      validators: [Validators.required, Validators.maxLength(2000)],
    }),
  });

  readonly messages = signal<ChatMessage[]>([
    {
      id: this.nextId(),
      role: 'assistant',
      content:
        "Bonjour, je suis l'assistant TalentMatch. Je peux vous aider sur les candidats, les offres, les compétences, les candidatures et les documents de recrutement. Posez votre question !",
      sentAt: new Date(),
    },
  ]);

  readonly loading = signal(false);
  readonly conversationId = signal(this.createConversationId());

  readonly suggestions = [
    'Combien de candidats sont enregistrés ?',
    'Liste des offres d emploi',
    'Que contient le guide d entretien ?',
    'Résume la politique de recrutement',
  ];

  constructor() {
    // Les autres pages proposent une question pre-remplie via ?q=...
    const preset = this.route.snapshot.queryParamMap.get('q');
    if (preset) {
      this.form.controls.message.setValue(preset.slice(0, 2000));
      queueMicrotask(() => this.send());
    }
  }

  send(): void {
    const request = this.form.controls.message.value.trim();
    if (!request || this.loading()) {
      return;
    }

    this.messages.update((list) => [
      ...list,
      { id: this.nextId(), role: 'user', content: request, sentAt: new Date() },
    ]);
    this.form.controls.message.setValue('');
    this.form.controls.message.disable();
    this.loading.set(true);
    this.scrollToBottom();

    this.chatService.send(request, this.conversationId()).subscribe({
      next: (content) => {
        this.messages.update((list) => [
          ...list,
          {
            id: this.nextId(),
            role: 'assistant',
            content: content?.trim() || '(réponse vide du serveur)',
            sentAt: new Date(),
          },
        ]);
        this.form.controls.message.enable();
        this.loading.set(false);
        this.scrollToBottom();
      },
      error: (error: Error) => {
        this.messages.update((list) => [
          ...list,
          {
            id: this.nextId(),
            role: 'error',
            content: error?.message ?? 'Erreur inconnue lors de l appel à l agent.',
            sentAt: new Date(),
          },
        ]);
        this.form.controls.message.enable();
        this.loading.set(false);
        this.toastService.error("L'assistant n'a pas pu répondre.");
        this.scrollToBottom();
      },
    });
  }

  ask(question: string): void {
    this.form.controls.message.setValue(question);
    this.send();
  }

  onEnter(event: Event): void {
    const keyboardEvent = event as KeyboardEvent;
    if (keyboardEvent.key === 'Enter' && !keyboardEvent.shiftKey && !this.loading()) {
      event.preventDefault();
      this.send();
    }
  }

  newConversation(): void {
    this.conversationId.set(this.createConversationId());
    this.messages.set([
      {
        id: this.nextId(),
        role: 'assistant',
        content: 'Nouvelle conversation démarrée. Comment puis-je vous aider ?',
        sentAt: new Date(),
      },
    ]);
    this.form.controls.message.setValue('');
    this.form.controls.message.enable();
    this.toastService.success('Nouvelle conversation démarrée.');
  }

  shortId(): string {
    const id = this.conversationId();
    return id.length > 20 ? `${id.slice(0, 20)}…` : id;
  }

  formatTime(date: Date): string {
    return date.toLocaleTimeString('fr-FR', { hour: '2-digit', minute: '2-digit' });
  }

  private nextId(): string {
    return `msg-${++this.messageCounter}`;
  }

  private createConversationId(): string {
    const random =
      typeof crypto !== 'undefined' && 'randomUUID' in crypto
        ? crypto.randomUUID()
        : `${Date.now()}-${Math.random().toString(36).slice(2)}`;
    return `conv-${random}`;
  }

  private scrollToBottom(): void {
    setTimeout(() => this.scrollAnchor()?.nativeElement.scrollIntoView({ block: 'end' }), 0);
  }
}
