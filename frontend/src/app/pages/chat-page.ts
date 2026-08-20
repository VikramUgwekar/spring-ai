import { Component, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { ApiService } from '../api/api.service';
import { ChatAnswer } from '../api/models';
import { errorText } from '../shared/error-text';
import { UseCaseExplainer } from '../shared/use-case-explainer';

@Component({
  selector: 'app-chat-page',
  imports: [FormsModule, UseCaseExplainer],
  template: `
    <app-use-case-explainer useCaseId="chat" />

    <form class="panel" (ngSubmit)="send()">
      <label>
        Question
        <textarea name="message" rows="3" [(ngModel)]="message" required></textarea>
      </label>
      <label class="inline">
        Temperature
        <input
          name="temperature"
          type="number"
          min="0"
          max="2"
          step="0.1"
          [(ngModel)]="temperature"
        />
      </label>
      <button type="submit" [disabled]="loading()">
        {{ loading() ? 'Calling model...' : 'Send' }}
      </button>
    </form>

    @if (error()) {
      <p class="error">{{ error() }}</p>
    }
    @let result = answer();
    @if (result) {
      <section class="panel">
        <p class="answer">{{ result.answer }}</p>
        <p class="meta">
          model: {{ result.model ?? 'n/a' }} - total tokens: {{ result.totalTokens ?? 'n/a' }}
        </p>
      </section>
    }
  `,
  styles: `
    .answer {
      white-space: pre-wrap;
    }
    .meta {
      color: #94a3b8;
      font-size: 0.85rem;
    }
  `,
})
export class ChatPage {
  private readonly api = inject(ApiService);

  protected message = 'What problem does Spring AI solve?';
  protected temperature = 0.7;
  protected readonly loading = signal(false);
  protected readonly error = signal<string | null>(null);
  protected readonly answer = signal<ChatAnswer | null>(null);

  protected send(): void {
    this.loading.set(true);
    this.error.set(null);
    this.api.chat(this.message, this.temperature).subscribe({
      next: (answer) => {
        this.answer.set(answer);
        this.loading.set(false);
      },
      error: (err: unknown) => {
        this.error.set(errorText(err));
        this.loading.set(false);
      },
    });
  }
}
