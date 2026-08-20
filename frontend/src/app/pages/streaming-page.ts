import { Component, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { ApiService } from '../api/api.service';
import { errorText } from '../shared/error-text';
import { UseCaseExplainer } from '../shared/use-case-explainer';

@Component({
  selector: 'app-streaming-page',
  imports: [FormsModule, UseCaseExplainer],
  template: `
    <app-use-case-explainer useCaseId="streaming" />

    <form class="panel" (ngSubmit)="stream()">
      <label>
        Question
        <textarea name="message" rows="3" [(ngModel)]="message" required></textarea>
      </label>
      <button type="submit" [disabled]="streaming()">
        {{ streaming() ? 'Streaming...' : 'Stream answer' }}
      </button>
    </form>

    @if (error()) {
      <p class="error">{{ error() }}</p>
    }
    @if (tokens()) {
      <section class="panel">
        <p class="answer">{{ tokens() }}</p>
      </section>
    }
  `,
  styles: `
    .answer {
      white-space: pre-wrap;
    }
  `,
})
export class StreamingPage {
  private readonly api = inject(ApiService);

  protected message = 'Explain retrieval augmented generation step by step.';
  protected readonly streaming = signal(false);
  protected readonly error = signal<string | null>(null);
  protected readonly tokens = signal('');

  protected async stream(): Promise<void> {
    this.streaming.set(true);
    this.error.set(null);
    this.tokens.set('');
    try {
      await this.api.streamChat(this.message, (token) =>
        this.tokens.update((text) => text + token),
      );
    } catch (err: unknown) {
      this.error.set(errorText(err));
    } finally {
      this.streaming.set(false);
    }
  }
}
